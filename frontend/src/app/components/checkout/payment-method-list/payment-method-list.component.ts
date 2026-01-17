import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, Router, RouterModule} from '@angular/router';
import {Subject, takeUntil} from 'rxjs';

import {PaymentMethodDto} from '../../../dtos/user-account/payment-method.dto';
import {CheckoutService} from '../../../services/checkout.service';
import {CartService} from '../../../services/cart.service';
import {NotificationService} from '../../../core/notification.service';
import {CartItemDto} from '../../../dtos/cart-item';

import {MatButtonModule} from '@angular/material/button';
import {MatDialog, MatDialogModule} from '@angular/material/dialog';
import {
  ConfirmPaymentDialogComponent,
  ConfirmPaymentDialogData
} from '../confirm-payment-dialog/confirm-payment-dialog.component';

@Component({
  selector: 'app-payment-method-list',
  standalone: true,
  templateUrl: './payment-method-list.component.html',
  styleUrls: ['./payment-method-list.component.scss'],
  imports: [
    CommonModule,
    RouterModule,
    MatButtonModule,
    MatDialogModule
  ]
})
export class PaymentMethodListComponent implements OnInit, OnDestroy {
  methods: PaymentMethodDto[] = [];
  loading = true;
  checkoutId?: number;

  private destroy$ = new Subject<void>();

  constructor(
    private checkoutService: CheckoutService,
    private cartService: CartService,
    private notify: NotificationService,
    private route: ActivatedRoute,
    private router: Router,
    private dialog: MatDialog
  ) {
  }

  ngOnInit(): void {
    const parentId = this.route.parent?.snapshot.paramMap.get('checkoutId');
    this.checkoutId = this.checkoutService.currentCheckoutId ?? (parentId ? Number(parentId) : undefined);

    this.ensureAddressThenLoadMethods();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  useSaved(method: PaymentMethodDto): void {
    if (!this.checkoutId) return;
    const checkout = this.checkoutService.currentCheckout;
    if (!checkout || checkout.status !== 'OPEN') return;

    const ref = this.dialog.open<ConfirmPaymentDialogComponent, ConfirmPaymentDialogData, boolean>(
      ConfirmPaymentDialogComponent,
      {
        width: '520px',
        autoFocus: false,
        restoreFocus: true,
        disableClose: true,
        panelClass: 'tl-dialog-surface',
        data: {
          title: 'Confirm payment',
          message: `Use ${method.brand} •••• ${method.last4} to complete this payment?`,
          confirmText: 'PAY NOW',
          cancelText: 'CANCEL'
        }
      }
    );

    ref.afterClosed().subscribe(ok => {
      if (!ok) return;

      this.checkoutService.pay(this.checkoutId!).subscribe({
        next: () => {
          this.checkoutService.setCheckout({...checkout, status: 'PAID'});
        },
        error: () => alert('Payment failed')
      });
    });
  }

  goToNewCard(): void {
    if (!this.checkoutId) return;
    this.router.navigate(['/checkout', this.checkoutId, 'payment-method', 'new']);
  }

  private ensureAddressThenLoadMethods(): void {
    this.cartService.getItems()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (items) => {
          if (this.needsShippingAddress(items) && !this.checkoutService.currentShippingAddress) {
            if (this.checkoutId) {
              this.router.navigate(['/checkout', this.checkoutId, 'address']);
            }
            return;
          }
          this.loadPaymentMethods();
        },
        error: () => {
          this.loadPaymentMethods();
        }
      });
  }

  private loadPaymentMethods(): void {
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

  private needsShippingAddress(items: CartItemDto[]): boolean {
    return items.some(item => this.isMerchItem(item) || this.isRewardItem(item));
  }

  private isMerchItem(item: CartItemDto): boolean {
    if (item.category) return true;
    if (item.description) return true;
    if (item.imageId) return true;
    return item.place == null && item.date == null;
  }

  private isRewardItem(item: CartItemDto): boolean {
    return (item.category || '').toUpperCase() === 'POINTS';
  }
}
