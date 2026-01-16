import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

import { CartService } from '../../services/cart.service';
import { CheckoutService } from '../../services/checkout.service';
import { UserAuthService } from '../../services/user-auth/user-auth.service';
import { NotificationService } from '../../core/notification.service';

import { CartItemDto } from '../../dtos/cart-item';
import { TicketComponent } from './ticket/ticket.component';

@Component({
  selector: 'app-cart',
  templateUrl: './cart.component.html',
  styleUrls: ['./cart.component.scss'],
  standalone: true,
  imports: [
    TicketComponent
  ]
})
export class CartComponent implements OnInit {

  items: CartItemDto[] = [];
  total = 0;

  constructor(
    private cartService: CartService,
    private checkoutService: CheckoutService,
    private authService: UserAuthService,
    private notify: NotificationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.redirectToOpenCheckoutOrLoadCart();
  }

  private redirectToOpenCheckoutOrLoadCart(): void {
    if (!this.authService.isAuthenticated()) {
      this.loadCart();
      return;
    }

    this.checkoutService.getOpenCartCheckoutId().subscribe({
      next: (checkoutId) => {
        if (checkoutId) {
          this.router.navigate(['/checkout', checkoutId]);
        } else {
          this.loadCart();
        }
      },
      error: () => {
        this.loadCart();
      }
    });
  }

  // load cart items
  loadCart(): void {
    this.cartService.getItems().subscribe({
      next: (items) => {
        this.items = items.slice().sort((a, b) => {
          const aTime = Date.parse(a.date);
          const bTime = Date.parse(b.date);
          if (Number.isNaN(aTime) && Number.isNaN(bTime)) return 0;
          if (Number.isNaN(aTime)) return 1;
          if (Number.isNaN(bTime)) return -1;
          return aTime - bTime;
        });
        this.loadTotal();
      },
      error: (err) => {
        console.error('Failed to load cart items', err);
      }
    });
  }

  // load total
  loadTotal(): void {
    this.cartService.getTotal().subscribe({
      next: (total) => {
        this.total = total;
      },
      error: (err) => {
        console.error('Failed to load total', err);
      }
    });
  }

  get formattedTotal(): string {
    return this.total.toFixed(2);
  }

  get canCheckout(): boolean {
    return this.items.length > 0 && !this.items.some(item => item.unavailable);
  }

  // delete item
  onDeleteItem(performanceId: number): void {
    this.cartService.deleteItem(performanceId).subscribe({
      next: () => this.loadCart(),
      error: (err) => {
        console.error('Failed to delete item', err);
      }
    });
  }

  // navigate to checkout
  goToCheckout(): void {
    if (!this.canCheckout) {
      if (!this.items.length) {
        this.notify.info('Your cart is empty.');
      } else {
        this.notify.info('Remove unavailable items before reserving.');
      }
      return;
    }

    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login'], { queryParams: { returnUrl: '/cart' } });
      return;
    }

    this.checkoutService.startCheckout().subscribe({
      next: (checkoutId: number) => {
        console.log('Checkout created with id:', checkoutId);
        this.router.navigate(['/checkout', checkoutId]);
      },
      error: (err) => {
        const message = err?.error?.message ?? 'Checkout failed. Please try again.';
        this.notify.error(message);
        console.error('Checkout failed', err);
      }
    });
  }

  // reserve tickets and navigate to reservations journal
  reserveTickets(): void {
    if (!this.canCheckout) {
      if (!this.items.length) {
        this.notify.info('Your cart is empty.');
      } else {
        this.notify.info('Remove unavailable items before checkout.');
      }
      return;
    }

    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login'], { queryParams: { returnUrl: '/cart' } });
      return;
    }

    this.cartService.reserveTickets().subscribe({
      next: () => {
        this.router.navigate(['/journal/reservations']);
      },
      error: (err) => {
        const message = err?.error?.message ?? 'Reservation failed. Please try again.';
        this.notify.error(message);
        console.error('Reservation failed', err);
      }
    });
  }
}
