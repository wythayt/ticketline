import {Component, OnInit, OnDestroy} from '@angular/core';
import {CommonModule} from '@angular/common';
import {
  ReactiveFormsModule,
  Validators,
  FormBuilder
} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import {Subject, interval, switchMap, takeUntil} from 'rxjs';

import {CheckoutService} from '../../services/checkout.service';
import {CardValidationService} from '../../services/card-validation.service';
import {CheckoutDto} from '../../dtos/checkout';
import {UserAuthService} from '../../services/user-auth/user-auth.service';
import {NotificationService} from '../../core/notification.service';

import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatButtonModule} from '@angular/material/button';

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
  isPaying = false;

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
    private authService: UserAuthService,
    private notify: NotificationService,
    private route: ActivatedRoute,
    private router: Router
  ) {
  }

  ngOnInit(): void {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login'], {
        queryParams: {returnUrl: this.router.url}
      });
      return;
    }

    const paramId = this.route.snapshot.paramMap.get('checkoutId');
    this.checkoutId = paramId ? Number(paramId) : undefined;

    if (!this.checkoutId) {
      this.notify.error('Checkout session not found.');
      this.router.navigate(['/cart']);
      return;
    }

    this.loadCheckout();
    this.startPolling();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  submit(): void {
    console.log('[PAY] submit() called');
    if (this.isPaying) return;

    if (!this.checkout || this.checkout.status !== 'OPEN') {
      this.notify.error('Checkout is not open.');
      return;
    }

    this.form.markAllAsTouched();

    if (this.form.invalid) {
      this.notify.error('Please fix the highlighted fields.');
      return;
    }

    const {cardNumber, expiry, cvc, email} = this.form.getRawValue();

    if (!this.cardValidator.isValidCardNumber(cardNumber)) {
      this.form.controls.cardNumber.setErrors({invalid: true});
      this.notify.error('Invalid card number.');
      return;
    }

    if (!this.cardValidator.isValidExpiry(expiry)) {
      this.form.controls.expiry.setErrors({invalid: true});
      this.notify.error('Invalid expiry date.');
      return;
    }

    if (!this.cardValidator.isValidCvc(cvc)) {
      this.form.controls.cvc.setErrors({invalid: true});
      this.notify.error('Invalid CVC.');
      return;
    }

    const payload = {receiptEmail: email};

    this.isPaying = true;

    this.checkoutService.pay(this.checkoutId!, payload).subscribe({
      next: () => {
        this.isPaying = false;
        if (this.checkout) this.checkout.status = 'PAID';
        this.destroy$.next();
      },
      error: (err) => {
        this.isPaying = false;
        const message =
          err?.error?.error ??
          err?.error?.message ??
          'Payment failed';
        this.notify.error(message);
      }
    });
  }

  private loadCheckout(): void {
    if (!this.checkoutId) return;

    this.checkoutService.getCheckout(this.checkoutId).subscribe({
      next: (dto) => {
        this.checkout = dto;
        if (dto.status === 'EXPIRED') this.handleExpired();
      },
      error: () => {
        this.notify.error('Checkout failed. Please try again.');
        this.router.navigate(['/cart']);
      }
    });
  }

  private startPolling(): void {
    if (!this.checkoutId) return;

    interval(5000)
      .pipe(
        takeUntil(this.destroy$),
        switchMap(() =>
          this.checkoutService.getCheckout(this.checkoutId!)
        )
      )
      .subscribe(dto => {
        this.checkout = dto;
        if (dto.status === 'EXPIRED') this.handleExpired();
        if (dto.status === 'PAID') this.destroy$.next();
      });
  }

  private handleExpired(): void {
    this.notify.error('Checkout expired.');
    this.router.navigate(['/cart']);
  }

  get formattedTimeLeft(): string {
    if (!this.checkout || this.checkout.status !== 'OPEN') return '00:00';
    const s = this.checkout.secondsLeft;
    return `${Math.floor(s / 60)}:${(s % 60)
      .toString()
      .padStart(2, '0')}`;
  }

  get f() {
    return this.form.controls;
  }

  onCardNumberInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    let value = input.value.replace(/\D+/g, '').slice(0, 16);
    const formatted = value.replace(/(.{4})/g, '$1 ').trim();
    this.form.controls.cardNumber.setValue(formatted, {
      emitEvent: false
    });
  }

  onExpiryInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    let value = input.value.replace(/\D+/g, '').slice(0, 4);

    if (value.length >= 3) {
      value = `${value.slice(0, 2)}/${value.slice(2)}`;
    }

    this.form.controls.expiry.setValue(value, {
      emitEvent: false
    });
  }
}
