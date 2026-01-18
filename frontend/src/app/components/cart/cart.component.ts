import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';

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
  tickets: CartItemDto[] = [];
  merchItems: CartItemDto[] = [];
  rewardItems: CartItemDto[] = [];
  total = 0;
  rewardPointsTotal = 0;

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
        this.items = items;
        this.applyDisplayItems(items);
        this.loadTotal();
      },
      error: (err) => {
        console.error('Failed to load cart items', err);
      }
    });
  }

  // load total
  loadTotal(): void {
    forkJoin({
      total: this.cartService.getTotal(),
      rewardPointsTotal: this.cartService.getRewardPointsTotal()
    }).subscribe({
      next: ({ total, rewardPointsTotal }) => {
        this.total = total;
        this.rewardPointsTotal = rewardPointsTotal;
      },
      error: (err) => {
        console.error('Failed to load total', err);
      }
    });
  }

  get formattedTotal(): string {
    return this.total.toFixed(2);
  }

  get totalLabel(): string {
    if (this.rewardPointsTotal > 0) {
      return `Total: ${this.formattedTotal} € + ${this.rewardPointsTotal} Br`;
    }
    return `Total: ${this.formattedTotal} €`;
  }

  get canCheckout(): boolean {
    return this.items.length > 0 && !this.items.some(item => item.unavailable);
  }

  merchImageUrl(imageId: CartItemDto['imageId']): string | null {
    if (imageId === null || imageId === undefined) return null;

    let id = String(imageId).trim();
    if (!id) return null;

    if (id.startsWith('/media/')) id = id.substring('/media/'.length);
    if (id.startsWith('media/')) id = id.substring('media/'.length);

    return `/media/${encodeURIComponent(id)}`;
  }

  merchInitial(title: string | null | undefined): string {
    const safe = (title || '').trim();
    return safe ? safe[0].toUpperCase() : '?';
  }

  formatMerchPrice(item: CartItemDto): string {
    const price = item.unavailable ? 0 : item.price;
    return price.toFixed(2);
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

  private applyDisplayItems(items: CartItemDto[]): void {
    this.tickets = items
      .filter((item) => !this.isMerchItem(item))
      .slice()
      .sort((a, b) => {
        const aTime = Date.parse(a.date ?? '');
        const bTime = Date.parse(b.date ?? '');
        if (Number.isNaN(aTime) && Number.isNaN(bTime)) return 0;
        if (Number.isNaN(aTime)) return 1;
        if (Number.isNaN(bTime)) return -1;
        return aTime - bTime;
      });
    this.merchItems = items
      .filter((item) => this.isMerchItem(item) && !this.isRewardItem(item))
      .slice()
      .sort((a, b) => (a.title || '').localeCompare(b.title || ''));
    this.rewardItems = items
      .filter((item) => this.isRewardItem(item))
      .slice()
      .sort((a, b) => (a.title || '').localeCompare(b.title || ''));
  }

  // delete item
  onDeleteItem(cartItemId: number): void {
    this.cartService.deleteItem(cartItemId).subscribe({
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

    const needsAddress = this.merchItems.length > 0 || this.rewardItems.length > 0;

    this.checkoutService.startCheckout().subscribe({
      next: (checkoutId: number) => {
        console.log('Checkout created with id:', checkoutId);
        this.checkoutService.setShippingAddress(null);
        const route = needsAddress
          ? ['/checkout', checkoutId, 'address']
          : ['/checkout', checkoutId];
        this.router.navigate(route);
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
