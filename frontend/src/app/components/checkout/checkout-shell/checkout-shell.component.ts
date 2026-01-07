import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, Router, RouterModule} from '@angular/router';
import {interval, Subject, Subscription, switchMap, takeUntil} from 'rxjs';

import {CheckoutService} from '../../../services/checkout.service';
import {CheckoutDto} from '../../../dtos/checkout';
import {UserAuthService} from '../../../services/user-auth/user-auth.service';
import {NotificationService} from '../../../core/notification.service';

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

  private destroy$ = new Subject<void>();
  private pollingSub?: Subscription;

  constructor(
    private checkoutService: CheckoutService,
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
        if (dto?.status === 'PAID') this.stopPolling();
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

        this.checkoutService.setCheckoutId(this.checkoutId);
        this.checkoutService.setCheckout(null);
        this.loadCheckout();
        this.startPolling();
      });
  }

  ngOnDestroy(): void {
    this.stopPolling();
    this.destroy$.next();
    this.destroy$.complete();
  }

  private loadCheckout(): void {
    if (!this.checkoutId) return;

    this.checkoutService.getCheckout(this.checkoutId).subscribe({
      next: (dto) => {
        this.checkoutService.setCheckout(dto);
        if (dto.status === 'EXPIRED') this.handleExpired();
      },
      error: (err) => {
        const message = err?.error?.message ?? 'Checkout failed. Please try again.';
        this.notify.error(message);
        this.router.navigate(['/cart']);
      }
    });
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

  private handleExpired(): void {
    this.stopPolling();
    alert('Checkout expired. Returning to cart.');
    this.router.navigate(['/cart']);
  }

  get formattedTimeLeft(): string {
    if (!this.checkout || this.checkout.status !== 'OPEN') return '00:00';
    const s = this.checkout.secondsLeft;
    return `${Math.floor(s / 60)}:${(s % 60).toString().padStart(2, '0')}`;
  }
}
