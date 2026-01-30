import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, Router, RouterModule} from '@angular/router';
import {interval, Subject, Subscription, switchMap, takeUntil} from 'rxjs';

import {CheckoutService} from '../../../services/checkout.service';
import {CheckoutDto} from '../../../dtos/checkout';
import {UserAuthService} from '../../../services/user-auth/user-auth.service';
import {NotificationService} from '../../../core/notification.service';
import {CartService} from '../../../services/cart.service';

@Component({
  selector: 'app-checkout-shell',
  standalone: true,
  templateUrl: './checkout-shell.component.html',
  styleUrls: ['./checkout-shell.component.scss'],
  imports: [
    CommonModule,
    RouterModule
  ]
})
export class CheckoutShellComponent implements OnInit, OnDestroy {
  checkout?: CheckoutDto;
  checkoutId?: number;
  displaySecondsLeft = 0;
  rewardPointsTotal = 0;

  private destroy$ = new Subject<void>();
  private pollingSub?: Subscription;
  private timeBaseSeconds?: number;
  private timeAnchorMs?: number;
  private paidRedirected = false;
  private paidRedirectTimer?: ReturnType<typeof setTimeout>;

  constructor(
    private checkoutService: CheckoutService,
    private cartService: CartService,
    private authService: UserAuthService,
    private notify: NotificationService,
    private route: ActivatedRoute,
    private router: Router
  ) {
  }

  ngOnInit(): void {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login'], {queryParams: {returnUrl: this.router.url}});
      return;
    }

    this.checkoutService.checkout$
      .pipe(takeUntil(this.destroy$))
      .subscribe(dto => {
        this.checkout = dto ?? undefined;
        if (dto?.status === 'OPEN') {
          this.timeBaseSeconds = dto.secondsLeft;
          this.timeAnchorMs = Date.now();
          this.updateDisplayTime();
        } else {
          this.displaySecondsLeft = 0;
        }
        if (dto?.status === 'PAID' && dto.checkoutId === this.checkoutId) {
          this.stopPolling();
          this.schedulePaidRedirect();
        }
      });

    this.route.paramMap
      .pipe(takeUntil(this.destroy$))
      .subscribe(params => {
        const paramId = params.get('checkoutId');
        this.checkoutId = paramId ? Number(paramId) : undefined;

        if (!this.checkoutId) {
          this.notify.error('Checkout session not found.');
          this.router.navigate(['/cart']);
          return;
        }

        if (this.paidRedirectTimer) {
          clearTimeout(this.paidRedirectTimer);
        }
        this.paidRedirected = false;

        this.checkoutService.setCheckoutId(this.checkoutId);
        this.checkoutService.setCheckout(null);
        this.loadCheckout();
        this.loadRewardPointsTotal();
        this.startPolling();
        this.startSmoothTimer();
      });
  }

  ngOnDestroy(): void {
    this.stopPolling();
    if (this.paidRedirectTimer) {
      clearTimeout(this.paidRedirectTimer);
    }
    this.destroy$.next();
    this.destroy$.complete();
  }

  private loadCheckout(): void {
    if (!this.checkoutId) return;

    this.checkoutService.getCheckout(this.checkoutId).subscribe({
      next: (dto) => {
        this.checkoutService.setCheckout(dto);
        this.ensureAddressIfNeeded(dto);
        if (dto.status === 'EXPIRED') this.handleExpired();
      },
      error: (err) => {
        const message = err?.error?.message ?? 'Checkout failed. Please try again.';
        this.notify.error(message);
        this.router.navigate(['/cart']);
      }
    });
  }

  private loadRewardPointsTotal(): void {
    this.cartService.getRewardPointsTotal().subscribe({
      next: (total) => {
        this.rewardPointsTotal = total;
      },
      error: () => {
        this.rewardPointsTotal = 0;
      }
    });
  }

  private ensureAddressIfNeeded(checkout: CheckoutDto): void {
    if (!this.checkoutId) return;
    if (checkout.status !== 'OPEN') return;
    if (!checkout.needsAddress) return;
    if (this.checkoutService.currentShippingAddress) return;
    if (this.router.url.includes(`/checkout/${this.checkoutId}/address`)) return;

    this.router.navigate(['/checkout', this.checkoutId, 'address']);
  }

  private startPolling(): void {
    this.stopPolling();
    if (!this.checkoutId) return;

    this.pollingSub = interval(5000)
      .pipe(
        takeUntil(this.destroy$),
        switchMap(() => this.checkoutService.getCheckout(this.checkoutId!))
      )
      .subscribe(dto => {
        this.checkoutService.setCheckout(dto);
        this.ensureAddressIfNeeded(dto);
        if (dto.status === 'EXPIRED') this.handleExpired();
        if (dto.status === 'PAID') this.stopPolling();
      });
  }

  private stopPolling(): void {
    if (this.pollingSub) {
      this.pollingSub.unsubscribe();
      this.pollingSub = undefined;
    }
  }

  private startSmoothTimer(): void {
    interval(100)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => this.updateDisplayTime());
  }

  private updateDisplayTime(): void {
    if (!this.checkout || this.checkout.status !== 'OPEN') {
      this.displaySecondsLeft = 0;
      return;
    }
    if (this.timeBaseSeconds == null || this.timeAnchorMs == null) {
      this.displaySecondsLeft = this.checkout.secondsLeft;
      return;
    }
    const elapsed = (Date.now() - this.timeAnchorMs) / 1000;
    const remaining = Math.max(0, Math.ceil(this.timeBaseSeconds - elapsed));
    this.displaySecondsLeft = remaining;
  }

  private handleExpired(): void {
    this.stopPolling();
    alert('Checkout expired. Returning to cart.');
    this.router.navigate(['/cart']);
  }

  private schedulePaidRedirect(): void {
    if (this.paidRedirected) return;
    this.paidRedirected = true;
    this.paidRedirectTimer = setTimeout(() => {
      this.router.navigate(['/']);
    }, 2000);
  }

  onCancel(): void {
    if (!this.checkoutId) {
      this.notify.error('Checkout session not found.');
      this.router.navigate(['/cart']);
      return;
    }

    this.checkoutService.cancel(this.checkoutId).subscribe({
      next: () => {
        this.stopPolling();
        this.checkoutService.setCheckout(null);
        this.router.navigate(['/cart']);
      },
      error: (err) => {
        const message = err?.error?.message ?? 'Failed to cancel checkout.';
        this.notify.error(message);
      }
    });
  }

  get formattedTimeLeft(): string {
    if (!this.checkout || this.checkout.status !== 'OPEN') return '00:00';
    const s = this.displaySecondsLeft;
    return `${Math.floor(s / 60)}:${(s % 60).toString().padStart(2, '0')}`;
  }

  get totalLabel(): string {
    const total = this.checkout?.totalPrice ?? 0;
    const points = this.rewardPointsTotal;

    if (points > 0 && total <= 0) {
      return `Total: ${points} P`;
    }

    if (points > 0) {
      return `Total: ${total.toFixed(2)} € + ${points} P`;
    }

    return `Total: ${total.toFixed(2)} €`;
  }
}
