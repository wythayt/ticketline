import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import {Subject, takeUntil} from 'rxjs';

import {CheckoutService} from '../../../services/checkout.service';
import {CheckoutDto} from '../../../dtos/checkout';
import {AddressDto} from '../../../dtos/user-account/address.dto';

import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatButtonModule} from '@angular/material/button';

@Component({
  selector: 'app-shipping-address',
  standalone: true,
  templateUrl: './shipping-address.component.html',
  styleUrls: ['./shipping-address.component.scss'],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule
  ]
})
export class ShippingAddressComponent implements OnInit, OnDestroy {
  checkout?: CheckoutDto;
  checkoutId?: number;

  private destroy$ = new Subject<void>();

  form = this.fb.group({
    line1: [
      '',
      [
        Validators.required,
        Validators.minLength(3),
        Validators.maxLength(100),
        Validators.pattern(/^[A-Za-z0-9\s.,'\/-]+$/)
      ]
    ],
    line2: [
      '',
      [
        Validators.maxLength(100),
        Validators.pattern(/^[A-Za-z0-9\s.,'\/-]*$/)
      ]
    ],
    city: [
      '',
      [
        Validators.required,
        Validators.minLength(2),
        Validators.maxLength(50),
        Validators.pattern(/^[A-Za-z\s\-']+$/)
      ]
    ],
    postalCode: [
      '',
      [
        Validators.required,
        Validators.pattern(/^[A-Za-z0-9\s-]{3,10}$/)
      ]
    ],
    country: [
      '',
      [
        Validators.required,
        Validators.maxLength(56),
        Validators.pattern(/^[A-Za-z\s\-']+$/)
      ]
    ]
  });

  constructor(
    private fb: FormBuilder,
    private checkoutService: CheckoutService,
    private route: ActivatedRoute,
    private router: Router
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

    const existing = this.checkoutService.currentShippingAddress;
    if (existing) {
      this.form.patchValue(existing);
    }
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

    const value = this.form.getRawValue();
    const address: AddressDto = {
      line1: value.line1 ?? '',
      line2: value.line2 || undefined,
      city: value.city ?? '',
      postalCode: value.postalCode ?? '',
      country: value.country ?? ''
    };

    this.checkoutService.setShippingAddress(address);
    if (this.checkout.totalPrice <= 0) {
      this.checkoutService.pay(this.checkoutId).subscribe({
        next: () => {
          this.checkout = {...this.checkout!, status: 'PAID'};
          this.checkoutService.setCheckout(this.checkout);
        },
        error: () => alert('Payment failed')
      });
      return;
    }

    this.router.navigate(['/checkout', this.checkoutId, 'payment-method']);
  }

  get f() {
    return this.form.controls;
  }
}
