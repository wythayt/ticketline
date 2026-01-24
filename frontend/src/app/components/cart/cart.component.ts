import { Component, OnInit } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';

import { CartService } from '../../services/cart.service';
import { CheckoutService } from '../../services/checkout.service';
import { UserAuthService } from '../../services/user-auth/user-auth.service';
import { NotificationService } from '../../core/notification.service';
import { MerchService } from '../../services/merch-and-rewards/merch.service';

import { CartItemDto } from '../../dtos/cart-item';
import { TicketComponent } from './ticket/ticket.component';

@Component({
  selector: 'app-cart',
  templateUrl: './cart.component.html',
  styleUrls: ['./cart.component.scss'],
  standalone: true,
  imports: [
    TicketComponent,
    ReactiveFormsModule,
    RouterLink
  ]
})
export class CartComponent implements OnInit {

  items: CartItemDto[] = [];
  tickets: CartItemDto[] = [];
  merchItems: CartItemDto[] = [];
  rewardItems: CartItemDto[] = [];
  total = 0;
  rewardPointsTotal = 0;
  appliedPoints = 0;
  pointsBalance = 0;
  availablePoints = 0;
  pointsControl = new FormControl<number>(0, {
    nonNullable: true,
    validators: [Validators.min(0)]
  });

  constructor(
    private cartService: CartService,
    private checkoutService: CheckoutService,
    public authService: UserAuthService,
    private notify: NotificationService,
    private router: Router,
    private merchService: MerchService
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
      rewardPointsTotal: this.cartService.getRewardPointsTotal(),
      appliedPoints: this.cartService.getRewardPointsDiscount(),
      pointsBalance: this.authService.isAuthenticated()
        ? this.merchService.getPoints()
        : of(0)
    }).subscribe({
      next: ({ total, rewardPointsTotal, appliedPoints, pointsBalance }) => {
        this.total = total;
        this.rewardPointsTotal = rewardPointsTotal;
        this.appliedPoints = appliedPoints;
        this.pointsBalance = pointsBalance;
        this.availablePoints = pointsBalance;
        this.updatePointsValidators();
        this.pointsControl.setValue(appliedPoints, { emitEvent: false });
      },
      error: (err) => {
        console.error('Failed to load total', err);
      }
    });
  }

  get formattedTotal(): string {
    return this.total.toFixed(2);
  }

  get formattedSubtotal(): string {
    return this.subtotal.toFixed(2);
  }

  get formattedVat(): string {
    return this.vatAmount.toFixed(2);
  }

  get subtotal(): number {
    return this.total + this.appliedPoints;
  }

  get vatAmount(): number {
    const grossTickets = this.items
      .filter((item) => !this.isMerchItem(item) && !this.isRewardItem(item))
      .reduce((sum, item) => sum + this.itemGross(item), 0);
    const grossMerch = this.items
      .filter((item) => this.isMerchItem(item) && !this.isRewardItem(item))
      .reduce((sum, item) => sum + this.itemGross(item), 0);

    const grossTotal = grossTickets + grossMerch;
    if (grossTotal <= 0) return 0;

    const discount = Math.min(this.appliedPoints, grossTotal);
    const merchShare = grossMerch / grossTotal;
    const ticketShare = grossTickets / grossTotal;

    const discountedMerch = Math.max(0, grossMerch - discount * merchShare);
    const discountedTickets = Math.max(0, grossTickets - discount * ticketShare);

    const vatMerch = discountedMerch - discountedMerch / 1.2;
    const vatTickets = discountedTickets - discountedTickets / 1.1;

    return Math.max(0, vatMerch + vatTickets);
  }

  get discountLabel(): string {
    return this.appliedPoints > 0
      ? `Points discount: -${this.appliedPoints} €`
      : '';
  }

  get maxDiscountPoints(): number {
    const maxByTotal = Math.max(0, Math.floor(this.subtotal));
    const maxByBalance = Math.max(0, this.pointsBalance - this.rewardPointsTotal);
    return Math.min(maxByBalance, maxByTotal);
  }

  get totalLabel(): string {
    if (this.rewardPointsTotal > 0 && this.total <= 0) {
      return `Total: ${this.rewardPointsTotal} P`;
    }
    if (this.rewardPointsTotal > 0) {
      return `Total: ${this.formattedTotal} € + ${this.rewardPointsTotal} P`;
    }
    return `Total: ${this.formattedTotal} €`;
  }

  get canCheckout(): boolean {
    return this.items.length > 0 && !this.items.some(item => item.unavailable);
  }

  get canUsePoints(): boolean {
    return this.authService.isAuthenticated() && this.maxDiscountPoints > 0;
  }

  get canApplyPoints(): boolean {
    return this.canUsePoints && this.pointsControl.valid;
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

  private itemGross(item: CartItemDto): number {
    if (item.unavailable) return 0;
    const qty = item.quantity ?? 0;
    const price = item.price ?? 0;
    return Math.max(0, price * qty);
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

  applyPointsDiscount(): void {
    if (!this.authService.isAuthenticated()) {
      this.notify.info('Log in to use reward points.');
      return;
    }

    this.pointsControl.markAsTouched();
    if (this.pointsControl.invalid) {
      return;
    }

    const desired = Math.max(0, Math.floor(this.pointsControl.value || 0));
    this.cartService.setRewardPointsDiscount(desired).subscribe({
      next: () => {
        this.appliedPoints = desired;
        this.loadTotal();
      },
      error: (err) => {
        const message = err?.error?.message ?? 'Failed to apply points discount.';
        this.notify.error(message);
        console.error('Failed to apply points discount', err);
      }
    });
  }

  clearPointsDiscount(): void {
    this.pointsControl.setValue(0);
    this.applyPointsDiscount();
  }

  private updatePointsValidators(): void {
    const max = this.maxDiscountPoints;
    this.pointsControl.setValidators([Validators.min(0), Validators.max(max)]);
    if (this.pointsControl.value > max) {
      this.pointsControl.setValue(max, { emitEvent: false });
    }
    this.pointsControl.updateValueAndValidity({ emitEvent: false });
  }
}
