import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

import { CartService } from '../../services/cart.service';
import { CheckoutService } from '../../services/checkout.service';
import { UserAuthService } from '../../services/user-auth/user-auth.service';
import { NotificationService } from '../../core/notification.service';

import { CartItemDto } from '../../dtos/cart-item';
import { TicketComponent } from './ticket/ticket.component';
import { forkJoin } from 'rxjs';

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
  displayTickets: CartItemDto[] = [];
  displayMerchItems: CartItemDto[] = [];
  displayRewardItems: CartItemDto[] = [];
  isDemo = false;
  total = 0;
  rewardPointsTotal = 0;
  demoTotal = 0;

  private readonly demoTickets: CartItemDto[] = [
    {
      id: -1,
      title: 'Brisbane',
      place: 'Brisbane Entertainment Centre',
      date: '2024-11-25T19:30:00',
      price: 15,
      quantity: 1,
      unavailable: false,
      categories: { Regular: 1 }
    },
    {
      id: -2,
      title: 'Epic',
      place: 'Brisbane Entertainment Centre',
      date: '2024-12-05T19:30:00',
      price: 0,
      quantity: 1,
      unavailable: true
    },
    {
      id: -3,
      title: 'Brisbane',
      place: 'Brisbane Entertainment Centre',
      date: '2024-11-25T19:30:00',
      price: 15,
      quantity: 1,
      unavailable: false
    }
  ];

  private readonly demoMerch: CartItemDto[] = [
    {
      id: -10,
      title: 'Canvas Tote',
      description: 'Durable cotton tote with event logo.',
      imageId: '/media/merch1.png',
      category: 'MONEY',
      place: null,
      date: null,
      price: 11,
      quantity: 1,
      unavailable: false
    },
    {
      id: -11,
      title: 'Sticker Pack',
      description: 'Set of 8 glossy vinyl stickers.',
      imageId: '/media/merch4.jpg',
      category: 'MONEY',
      place: null,
      date: null,
      price: 9,
      quantity: 1,
      unavailable: false
    },
    {
      id: -12,
      title: 'Enamel Pin',
      description: 'Limited edition enamel pin.',
      imageId: '/media/merch5.jpg',
      category: 'MONEY',
      place: null,
      date: null,
      price: 7,
      quantity: 1,
      unavailable: false
    }
  ];

  private readonly demoRewards: CartItemDto[] = [
    {
      id: -20,
      title: 'Poster A2',
      description: 'High-quality art print poster.',
      imageId: '/media/merch2.png',
      category: 'POINTS',
      place: null,
      date: null,
      price: 11,
      quantity: 1,
      unavailable: false
    },
    {
      id: -21,
      title: 'Lanyard',
      description: 'Woven lanyard with metal clasp.',
      imageId: '/media/merch6.jpg',
      category: 'POINTS',
      place: null,
      date: null,
      price: 8,
      quantity: 1,
      unavailable: false
    },
    {
      id: -22,
      title: 'Sticker Pack',
      description: 'Set of 8 glossy vinyl stickers.',
      imageId: '/media/merch3.jpg',
      category: 'POINTS',
      place: null,
      date: null,
      price: 6,
      quantity: 1,
      unavailable: false
    }
  ];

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
      },
      error: (err) => {
        console.error('Failed to load cart items', err);
        this.applyDisplayItems([]);
      }
    });
  }

  // load total
  loadTotal(): void {
    if (!this.authService.isAuthenticated()) {
      this.total = 0;
      this.rewardPointsTotal = 0;
      return;
    }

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
    return this.displayTotal.toFixed(2);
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

  get displayTotal(): number {
    return this.isDemo ? this.demoTotal : this.total;
  }

  merchImageUrl(imageId: CartItemDto['imageId']): string | null {
    if (imageId === null || imageId === undefined) return null;

    let id = String(imageId).trim();
    if (!id) return null;

    if (id.startsWith('/media/')) id = id.substring('/media/'.length);
    if (id.startsWith('media/')) id = id.substring('media/'.length);

    return `/media/${encodeURIComponent(id)}`;
  }

  merchInitial(title: string | null): string {
    const safe = (title || '').trim();
    return safe ? safe[0].toUpperCase() : '?';
  }

  formatMerchPrice(item: CartItemDto): string {
    const price = item.unavailable ? 0 : item.price;
    return price.toFixed(2);
  }

  private isMerchItem(item: CartItemDto): boolean {
    return Boolean(item.category);
  }

  private isRewardItem(item: CartItemDto): boolean {
    return (item.category || '').toUpperCase() === 'POINTS';
  }

  private hasMerchOrRewards(): boolean {
    return this.items.some((item) => this.isMerchItem(item));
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

    this.isDemo = items.length === 0;
    if (this.isDemo) {
      this.displayTickets = this.demoTickets;
      this.displayMerchItems = this.demoMerch;
      this.displayRewardItems = this.demoRewards;
      this.demoTotal = this.calculateDemoTotal();
      return;
    }

    this.displayTickets = this.tickets;
    this.displayMerchItems = this.merchItems;
    this.displayRewardItems = this.rewardItems;
    this.loadTotal();
  }

  private calculateDemoTotal(): number {
    const all = [...this.demoTickets, ...this.demoMerch, ...this.demoRewards];
    return all
      .filter((item) => !item.unavailable)
      .reduce((sum, item) => sum + (item.price || 0), 0);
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

    this.checkoutService.startCheckout().subscribe({
      next: (checkoutId: number) => {
        console.log('Checkout created with id:', checkoutId);
        this.checkoutService.clearCheckoutAddress();
        if (this.hasMerchOrRewards()) {
          this.router.navigate(['/checkout', checkoutId, 'address']);
        } else {
          this.router.navigate(['/checkout', checkoutId]);
        }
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
