import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  ReactiveFormsModule,
  Validators,
  FormBuilder
} from '@angular/forms';
import { Router } from '@angular/router';
import { Subject, interval, switchMap, takeUntil } from 'rxjs';

import { CheckoutService } from '../../services/checkout.service';
import { CardValidationService } from '../../services/card-validation.service';
import { CheckoutDto } from '../../dtos/checkout';

import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-checkout',
  standalone: true,
  templateUrl: './checkout.component.html',
  styleUrls: ['./checkout.component.scss'],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule
  ]
})
export class CheckoutComponent implements OnInit, OnDestroy {

  checkout?: CheckoutDto;
  checkoutId?: number;

  private destroy$ = new Subject<void>();

  form = this.fb.group({
    cardNumber: [
      '',
      [Validators.required, Validators.pattern(/^[0-9 ]+$/)]
    ],
    expiry: [
      '',
      [Validators.required, Validators.pattern(/^\d{2}\/\d{2}$/)]
    ],
    cvc: [
      '',
      [Validators.required, Validators.pattern(/^\d{3}$/)]
    ],
    email: [
      '',
      [Validators.required, Validators.email]
    ]
  });

  constructor(
    private fb: FormBuilder,
    private checkoutService: CheckoutService,
    private cardValidator: CardValidationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.startCheckout();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private startCheckout(): void {
    this.checkoutService.startCheckout().subscribe({
      next: id => {
        this.checkoutId = id;
        this.loadCheckout();
        this.startPolling();
      },
      error: () => this.router.navigate(['/cart'])
    });
  }

  private loadCheckout(): void {
    if (!this.checkoutId) return;

    this.checkoutService.getCheckout(this.checkoutId).subscribe(dto => {
      this.checkout = dto;
      if (dto.status === 'EXPIRED') this.handleExpired();
    });
  }

  private startPolling(): void {
    if (!this.checkoutId) return;

    interval(5000)
      .pipe(
        takeUntil(this.destroy$),
        switchMap(() => this.checkoutService.getCheckout(this.checkoutId!))
      )
      .subscribe(dto => {
        this.checkout = dto;
        if (dto.status === 'EXPIRED') this.handleExpired();
        if (dto.status === 'PAID') this.destroy$.next();
      });
  }

  submit(): void {
    if (!this.checkout || this.checkout.status !== 'OPEN') return;

    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    const { cardNumber, expiry, cvc } = this.form.getRawValue();

    if (!this.cardValidator.isValidCardNumber(cardNumber)) {
      this.form.controls.cardNumber.setErrors({ invalid: true });
      return;
    }

    if (!this.cardValidator.isValidExpiry(expiry)) {
      this.form.controls.expiry.setErrors({ invalid: true });
      return;
    }

    if (!this.cardValidator.isValidCvc(cvc)) {
      this.form.controls.cvc.setErrors({ invalid: true });
      return;
    }

    this.checkoutService.pay(this.checkoutId!).subscribe({
      next: () => {
        if (this.checkout) this.checkout.status = 'PAID';
        this.destroy$.next();
      },
      error: () => alert('Payment failed')
    });
  }

  handleExpired(): void {
    alert('Checkout expired. Returning to cart.');
    this.router.navigate(['/cart']);
  }

  get formattedTimeLeft(): string {
    if (!this.checkout || this.checkout.status !== 'OPEN') return '00:00';
    const s = this.checkout.secondsLeft;
    return `${Math.floor(s / 60)}:${(s % 60).toString().padStart(2, '0')}`;
  }

  get f() {
    return this.form.controls;
  }

  onCardNumberInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    let value = input.value.replace(/\D+/g, '').slice(0, 16);
    const formatted = value.replace(/(.{4})/g, '$1 ').trim();
    this.form.controls.cardNumber.setValue(formatted, { emitEvent: false });
  }

  onExpiryInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    let value = input.value.replace(/\D+/g, '').slice(0, 4);

    if (value.length >= 3) {
      value = `${value.slice(0, 2)}/${value.slice(2)}`;
    }

    this.form.controls.expiry.setValue(value, { emitEvent: false });
  }
}
