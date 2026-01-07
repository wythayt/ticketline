import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, Router, RouterModule} from '@angular/router';
import {Subject, takeUntil} from 'rxjs';

import {PaymentMethodDto} from '../../../dtos/user-account/payment-method.dto';
import {CheckoutService} from '../../../services/checkout.service';
import {NotificationService} from '../../../core/notification.service';
import {SelectedPaymentMethodService} from '../../../services/selected-payment-method.service';

import {MatButtonModule} from '@angular/material/button';

@Component({
  selector: 'app-payment-method-list',
  standalone: true,
  templateUrl: './payment-method-list.component.html',
  styleUrls: ['./payment-method-list.component.scss'],
  imports: [
    CommonModule,
    RouterModule,
    MatButtonModule
  ]
})
export class PaymentMethodListComponent implements OnInit, OnDestroy {
  methods: PaymentMethodDto[] = [];
  loading = true;
  checkoutId?: number;

  private destroy$ = new Subject<void>();

  constructor(
    private checkoutService: CheckoutService,
    private selectedPayment: SelectedPaymentMethodService,
    private notify: NotificationService,
    private route: ActivatedRoute,
    private router: Router
  ) {
  }

  ngOnInit(): void {
    const parentId = this.route.parent?.snapshot.paramMap.get('checkoutId');
    this.checkoutId = this.checkoutService.currentCheckoutId ?? (parentId ? Number(parentId) : undefined);

    this.checkoutService.listPaymentMethods()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (methods) => {
          this.methods = methods;
          this.loading = false;
          if (!methods.length) this.goToNewCard();
        },
        error: (err) => {
          this.loading = false;
          const message = err?.error?.message ?? 'Failed to load payment methods.';
          this.notify.error(message);
        }
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  useSaved(method: PaymentMethodDto): void {
    if (!this.checkoutId) return;
    this.selectedPayment.setSelected(method.paymentRef);

    const checkout = this.checkoutService.currentCheckout;
    if (!checkout || checkout.status !== 'OPEN') return;

    this.notify.info('Using saved card for payment.');
    this.checkoutService.pay(this.checkoutId).subscribe({
      next: () => {
        this.checkoutService.setCheckout({...checkout, status: 'PAID'});
      },
      error: () => alert('Payment failed')
    });
  }

  goToNewCard(): void {
    if (!this.checkoutId) return;
    this.router.navigate(['/checkout', this.checkoutId, 'payment-method', 'new']);
  }
}
