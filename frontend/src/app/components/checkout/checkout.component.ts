import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Subject, interval, switchMap, takeUntil } from 'rxjs';

import { CheckoutService } from '../../services/checkout.service';
import { CardValidationService } from '../../services/card-validation.service';
import { CheckoutDto } from '../../dtos/checkout';

// Angular Material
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

  checkout!: CheckoutDto;
  checkoutId!: number;

  private destroy$ = new Subject<void>();

  form = this.fb.group({
    cardNumber: ['', Validators.required],
    expiry: ['', Validators.required],
    cvc: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]]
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
    this.checkoutService.getCheckout(this.checkoutId).subscribe(dto => {
      this.checkout = dto;
      if (dto.status === 'EXPIRED') {
        this.handleExpired();
      }
    });
  }

  private startPolling(): void {
    interval(5000)
      .pipe(
        takeUntil(this.destroy$),
        switchMap(() => this.checkoutService.getCheckout(this.checkoutId))
      )
      .subscribe(dto => {
        this.checkout = dto;

        if (dto.status === 'EXPIRED') {
          this.handleExpired();
        }

        if (dto.status === 'COMPLETED') {
          this.destroy$.next();
        }
      });
  }

  submit(): void {
    if (!this.checkout || this.checkout.status !== 'ACTIVE') {
      return;
    }

    const { cardNumber, expiry, cvc, email } = this.form.value;

    if (!this.cardValidator.isValidCardNumber(cardNumber!)) {
      this.form.get('cardNumber')?.setErrors({ invalid: true });
      return;
    }

    if (!this.cardValidator.isValidExpiry(expiry!)) {
      this.form.get('expiry')?.setErrors({ invalid: true });
      return;
    }

    if (!this.cardValidator.isValidCvc(cvc!)) {
      this.form.get('cvc')?.setErrors({ invalid: true });
      return;
    }

    this.checkoutService.pay(this.checkoutId, email!).subscribe({
      next: () => {
        this.checkout.status = 'COMPLETED';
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
    if (!this.checkout || this.checkout.status !== 'ACTIVE') {
      return '00:00';
    }

    const s = this.checkout.secondsLeft;
    return `${Math.floor(s / 60)}:${(s % 60).toString().padStart(2, '0')}`;
  }
}
