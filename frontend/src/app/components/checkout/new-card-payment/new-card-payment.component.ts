import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {Subject, takeUntil} from 'rxjs';
import {ActivatedRoute} from '@angular/router';
import {CheckoutService} from '../../../services/checkout.service';
import {CardValidationService} from '../../../services/card-validation.service';
import {CheckoutDto} from '../../../dtos/checkout';
import {NotificationService} from '../../../core/notification.service';

import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatButtonModule} from '@angular/material/button';
import {MatCheckboxModule} from '@angular/material/checkbox';

@Component({
  selector: 'app-new-card-payment',
  standalone: true,
  templateUrl: './new-card-payment.component.html',
  styleUrls: ['./new-card-payment.component.scss'],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatCheckboxModule
  ]
})
export class NewCardPaymentComponent implements OnInit, OnDestroy {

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
    ],
    saveCard: [false]
  });

  constructor(
    private fb: FormBuilder,
    private checkoutService: CheckoutService,
    private cardValidator: CardValidationService,
    private notify: NotificationService,
    private route: ActivatedRoute
  ) {
  }

  ngOnInit(): void {
    const parentId = this.route.parent?.snapshot.paramMap.get('checkoutId');
    this.checkoutId = this.checkoutService.currentCheckoutId ?? (parentId ? Number(parentId) : undefined);
    this.checkoutService.checkout$
      .pipe(takeUntil(this.destroy$))
      .subscribe(dto => {
        this.checkout = dto ?? undefined;
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  submit(): void {
    if (!this.checkout || this.checkout.status !== 'OPEN') return;
    if (!this.checkoutId) return;

    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    const {cardNumber, expiry, cvc, saveCard} = this.form.getRawValue();

    if (!this.cardValidator.isValidCardNumber(cardNumber)) {
      this.form.controls.cardNumber.setErrors({invalid: true});
      return;
    }

    if (!this.cardValidator.isValidExpiry(expiry)) {
      this.form.controls.expiry.setErrors({invalid: true});
      return;
    }

    if (!this.cardValidator.isValidCvc(cvc)) {
      this.form.controls.cvc.setErrors({invalid: true});
      return;
    }

    if (saveCard) {
      const sanitized = cardNumber.replace(/\s+/g, '');
      const last4 = sanitized.slice(-4);
      const paymentRef = `pm_checkout_${last4}`;
      this.checkoutService.addPaymentMethod({
        paymentRef,
        billingAddress: {
          line1: 'N/A',
          line2: null,
          city: 'N/A',
          postalCode: '00000',
          country: 'US'
        }
      }).subscribe({
        next: () => this.submitPayment(),
        error: (err) => {
          const message = err?.error?.message ?? 'Failed to save card.';
          this.notify.info(message);
          this.submitPayment();
        }
      });
      return;
    }

    this.submitPayment();
  }

  get f() {
    return this.form.controls;
  }

  onCardNumberInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    let value = input.value.replace(/\D+/g, '').slice(0, 16);
    const formatted = value.replace(/(.{4})/g, '$1 ').trim();
    this.form.controls.cardNumber.setValue(formatted, {emitEvent: false});
  }

  onExpiryInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    let value = input.value.replace(/\D+/g, '').slice(0, 4);

    if (value.length >= 3) {
      value = `${value.slice(0, 2)}/${value.slice(2)}`;
    }

    this.form.controls.expiry.setValue(value, {emitEvent: false});
  }

  private submitPayment(): void {
    this.checkoutService.pay(this.checkoutId!).subscribe({
      next: () => {
        if (this.checkout) {
          this.checkout = {...this.checkout, status: 'PAID'};
          this.checkoutService.setCheckout(this.checkout);
        }
        this.destroy$.next();
      },
      error: () => alert('Payment failed')
    });
  }
}
