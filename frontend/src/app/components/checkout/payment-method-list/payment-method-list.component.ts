import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, Router, RouterModule} from '@angular/router';
import {Subject, takeUntil} from 'rxjs';

import {PaymentMethodDto} from '../../../dtos/user-account/payment-method.dto';
import {CheckoutService} from '../../../services/checkout.service';
import {NotificationService} from '../../../core/notification.service';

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
  paying = false;

  private destroy$ = new Subject<void>();

  constructor(
    private checkoutService: CheckoutService,
    private notify: NotificationService,
    private route: ActivatedRoute,
    private router: Router,
    private dialog: MatDialog
  ) {
  }

  ngOnInit(): void {
    const parentId = this.route.parent?.snapshot.paramMap.get('checkoutId');
    this.checkoutId = this.checkoutService.currentCheckoutId ?? (parentId ? Number(parentId) : undefined);

    const checkout = this.checkoutService.currentCheckout;
    if (this.checkoutId && checkout?.status === 'OPEN' && checkout.totalPrice <= 0) {
      this.paying = true;
      this.checkoutService.pay(this.checkoutId).subscribe({
        next: () => {
          this.checkoutService.setCheckout({...checkout, status: 'PAID'});
        },
        error: () => {
          this.paying = false;
          alert('Payment failed');
        }
      });
      return;
    }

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
    if (this.paying) return;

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

      this.paying = true;
      this.checkoutService.pay(this.checkoutId!).subscribe({
        next: () => {
          this.checkoutService.setCheckout({...checkout, status: 'PAID'});
        },
        error: () => {
          this.paying = false;
          alert('Payment failed');
        }
      });
    });
  }

  goToNewCard(): void {
    if (!this.checkoutId) return;
    this.router.navigate(['/checkout', this.checkoutId, 'payment-method', 'new']);
  }

  private ensureAddressThenLoadMethods(): void {
    if (!this.checkoutId) return;

    const checkout = this.checkoutService.currentCheckout;
    if (checkout?.needsAddress && !this.checkoutService.currentShippingAddress) {
      this.router.navigate(['/checkout', this.checkoutId, 'address']);
      return;
    }

    if (checkout) {
      this.loadPaymentMethods();
      return;
    }

    this.checkoutService.getCheckout(this.checkoutId)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (dto) => {
          this.checkoutService.setCheckout(dto);
          if (dto.needsAddress && !this.checkoutService.currentShippingAddress) {
            this.router.navigate(['/checkout', this.checkoutId, 'address']);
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

}
