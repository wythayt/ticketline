import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, ReactiveFormsModule} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import {Subject, takeUntil} from 'rxjs';

import {CheckoutService} from '../../../services/checkout.service';
import {CheckoutDto} from '../../../dtos/checkout';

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
    fullName: [''],
    phone: [''],
    line1: [''],
    line2: [''],
    city: [''],
    state: [''],
    postalCode: [''],
    country: ['']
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
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  submit(): void {
    const value = this.form.getRawValue();
    const hasAnyValue = Object.values(value).some(v => Boolean((v ?? '').toString().trim()));

    if (hasAnyValue) {
      this.checkoutService.setCheckoutAddress({
        fullName: value.fullName?.trim() || undefined,
        phone: value.phone?.trim() || undefined,
        line1: value.line1?.trim() || undefined,
        line2: value.line2?.trim() || undefined,
        city: value.city?.trim() || undefined,
        state: value.state?.trim() || undefined,
        postalCode: value.postalCode?.trim() || undefined,
        country: value.country?.trim() || undefined
      });
    } else {
      this.checkoutService.clearCheckoutAddress();
    }

    if (this.checkoutId) {
      this.router.navigate(['/checkout', this.checkoutId, 'payment-method']);
    }
  }
}
