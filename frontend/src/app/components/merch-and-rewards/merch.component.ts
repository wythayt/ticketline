import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, NavigationEnd, Router, RouterLink} from '@angular/router';
import {filter, Subject, takeUntil} from 'rxjs';
import {MerchDto, MerchService, MerchTab} from '../../services/merch-and-rewards/merch.service';
import {UserAuthService} from '../../services/user-auth/user-auth.service';
import {NotificationService} from '../../core/notification.service';
import {CartService} from '../../services/cart.service';

type QtyById = Record<number, number>;
type BusyById = Record<number, boolean>;
type CartIdByMerchId = Record<number, number>;

@Component({
  selector: 'app-merch-page',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './merch.component.html',
  styleUrls: ['./merch.component.scss'],
})
export class MerchComponent implements OnInit, OnDestroy {
  points = 0;
  pointsEnabled = false;

  tab: MerchTab = 'ALL';
  loading = true;
  error: string | null = null;

  items: MerchDto[] = [];
  filtered: MerchDto[] = [];

  qty: QtyById = {};
  cartIdByMerchId: CartIdByMerchId = {};
  busy: BusyById = {};

  visibleCount = 6;
  @ViewChild('grid') private grid?: ElementRef<HTMLDivElement>;
  @ViewChild('moreButton') private moreButton?: ElementRef<HTMLButtonElement>;
  gridMaxHeight: number | null = null;
  gridAnimating = false;

  private readonly destroy$ = new Subject<void>();

  constructor(
    protected readonly merchService: MerchService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly authService: UserAuthService,
    private readonly notify: NotificationService,
    private readonly cartService: CartService
  ) {
  }

  ngOnInit(): void {
    this.loading = true;
    this.error = null;

    this.route.queryParamMap.subscribe(p => {
      const t = p.get('tab');
      const v = p.get('visible');

      if (t === 'ALL' || t === 'MERCH' || t === 'REWARD') this.tab = t;
      if (v) this.visibleCount = Math.max(6, Number(v) || this.visibleCount);
      this.applyFilter();
    });

    this.router.events
      .pipe(
        filter(e => e instanceof NavigationEnd),
        takeUntil(this.destroy$)
      )
      .subscribe(() => {
        if (this.router.url.startsWith('/merch')) {
          this.refreshPoints();
          this.reloadCart();
        }
      });

    this.refreshPoints();

    this.merchService.getMerch().subscribe({
      next: (items) => {
        this.items = items ?? [];
        this.applyFilter();
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load merch.';
        this.loading = false;
      },
    });

    this.reloadCart();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private refreshPoints(): void {
    if (!this.authService.isAuthenticated()) {
      this.pointsEnabled = false;
      this.points = 0;
      return;
    }

    this.pointsEnabled = true;
    this.merchService.getPoints().subscribe({
      next: (p) => (this.points = p),
      error: () => {
        this.points = 0;
        this.pointsEnabled = false;
      },
    });
  }

  hasEnoughPoints(item: MerchDto): boolean {
    if (!this.merchService.isReward(item)) return true;
    return this.canAffordReward(item, 1);
  }

  canAdd(item: MerchDto): boolean {
    if (this.isBusy(item.id)) return false;
    if (this.stock(item) <= 0) return false;
    if (this.getQty(item.id) > 0) return true;
    return this.canAffordReward(item, 1);
  }

  private reloadCart(): void {
    this.merchService.getCart().subscribe({
      next: (cart) => {
        const qtyMap: QtyById = {};
        const idMap: CartIdByMerchId = {};

        for (const c of cart) {
          qtyMap[c.merchId] = c.quantity;
          idMap[c.merchId] = c.cartItemId;
        }

        this.qty = qtyMap;
        this.cartIdByMerchId = idMap;
      },
      error: () => {
        this.qty = {};
        this.cartIdByMerchId = {};
      },
    });
  }

  setTab(tab: MerchTab): void {
    this.tab = tab;
    this.visibleCount = 6;
    this.applyFilter();
  }

  applyFilter(): void {
    const all = this.items ?? [];
    if (this.tab === 'ALL') {
      this.filtered = all;
      return;
    }

    if (this.tab === 'MERCH') {
      this.filtered = all.filter(i => !this.merchService.isReward(i));
      return;
    }

    this.filtered = all.filter(i => this.merchService.isReward(i));
  }

  visibleItems(): MerchDto[] {
    return this.filtered.slice(0, this.visibleCount);
  }

  toggleVisible(): void {
    const button = this.moreButton?.nativeElement;
    const prevTop = button?.getBoundingClientRect().top ?? null;
    const nextCount = this.visibleCount < this.filtered.length
      ? Math.min(this.visibleCount + 6, this.filtered.length)
      : 6;

    this.animateGridTo(nextCount, prevTop);
  }

  getQty(id: number): number {
    return this.qty[id] ?? 0;
  }

  isBusy(id: number): boolean {
    return this.busy[id] === true;
  }

  stock(item: MerchDto): number {
    return Number(item.quantity ?? 0);
  }

  canInc(item: MerchDto): boolean {
    if (!this.canAdd(item)) return false;
    const nextQty = this.getQty(item.id) + 1;
    if (nextQty > this.stock(item)) return false;
    return this.canAffordReward(item, nextQty);
  }

  canIncStock(item: MerchDto): boolean {
    return this.getQty(item.id) < this.stock(item);
  }


  canDec(item: MerchDto): boolean {
    return this.getQty(item.id) > 0;
  }

  addToCart(item: MerchDto): void {
    if (!this.canAdd(item)) return;
    if (!this.authService.isAuthenticated()) {
      this.notify.loginToGetAccess("Please log in to add items to cart.");
      return;
    }
    const delta = 1;
    this.cartService.adjustCartCount(delta);
    this.busy[item.id] = true;
    this.merchService.add(item.id, 1).subscribe({
      next: () => {
        this.merchService.getCart().subscribe({
          next: (cart) => {
            const found = cart.find(c => c.merchId === item.id);
            this.qty = {...this.qty, [item.id]: found?.quantity ?? 1};
            if (found) this.cartIdByMerchId = {...this.cartIdByMerchId, [item.id]: found.cartItemId};
            this.busy[item.id] = false;
            this.refreshPoints();
            this.cartService.refreshCartCount();
          },
          error: () => {
            this.qty = {...this.qty, [item.id]: 1};
            this.busy[item.id] = false;
            this.refreshPoints();
            this.cartService.refreshCartCount();
          }
        });
      },
      error: () => {
        this.cartService.adjustCartCount(-delta);
        this.busy[item.id] = false;
      },
    });
  }

  inc(item: MerchDto): void {
    if (this.isBusy(item.id) || !this.canIncStock(item)) return;

    const nextQty = this.getQty(item.id) + 1;
    if (!this.canAffordReward(item, nextQty)) {
      this.notify.error('Not enough points for another item.');
      return;
    }
    const delta = 1;
    this.cartService.adjustCartCount(delta);
    this.busy[item.id] = true;

    this.merchService.setQty(item.id, nextQty).subscribe({
      next: () => {
        this.qty = {...this.qty, [item.id]: nextQty};
        this.busy[item.id] = false;
        this.refreshPoints();
        this.cartService.refreshCartCount();
      },
      error: () => {
        this.cartService.adjustCartCount(-delta);
        this.busy[item.id] = false;
      },
    });
  }

  dec(item: MerchDto): void {
    if (this.isBusy(item.id) || !this.canDec(item)) return;

    const nextQty = this.getQty(item.id) - 1;
    const delta = -1;
    this.cartService.adjustCartCount(delta);
    this.busy[item.id] = true;

    if (nextQty > 0) {
      this.merchService.setQty(item.id, nextQty).subscribe({
        next: () => {
          this.qty = {...this.qty, [item.id]: nextQty};
          this.busy[item.id] = false;
          this.refreshPoints();
          this.cartService.refreshCartCount();
        },
        error: () => {
          this.cartService.adjustCartCount(-delta);
          this.busy[item.id] = false;
        },
      });
      return;
    }

    const cartItemId = this.cartIdByMerchId[item.id];
    if (!cartItemId) {
      this.reloadCart();
      this.cartService.refreshCartCount();
      this.busy[item.id] = false;
      this.refreshPoints();
      return;
    }

    this.merchService.remove(cartItemId).subscribe({
      next: () => {
        const qtyCopy = {...this.qty};
        const idCopy = {...this.cartIdByMerchId};
        delete qtyCopy[item.id];
        delete idCopy[item.id];
        this.qty = qtyCopy;
        this.cartIdByMerchId = idCopy;
        this.busy[item.id] = false;
        this.refreshPoints();
        this.cartService.refreshCartCount();
      },
      error: () => {
        this.cartService.adjustCartCount(-delta);
        this.busy[item.id] = false;
      },
    });
  }

  priceText(item: MerchDto): string {
    return this.merchService.formatPrice(item);
  }

  imageUrl(item: MerchDto): string | null {
    return this.merchService.merchImageUrl(item.imageId);
  }

  onGridTransitionEnd(event: TransitionEvent): void {
    if (event.propertyName !== 'max-height') return;
    this.gridAnimating = false;
    this.gridMaxHeight = null;
  }

  private animateGridTo(nextCount: number, prevButtonTop: number | null): void {
    const gridEl = this.grid?.nativeElement;
    if (!gridEl) {
      this.visibleCount = nextCount;
      return;
    }

    const prevHeight = gridEl.getBoundingClientRect().height;
    this.gridAnimating = true;
    this.gridMaxHeight = prevHeight;
    this.visibleCount = nextCount;

    requestAnimationFrame(() => {
      const nextHeight = gridEl.scrollHeight;
      this.gridMaxHeight = nextHeight;
      this.adjustScrollPosition(prevButtonTop);
    });
  }

  private adjustScrollPosition(prevButtonTop: number | null): void {
    const button = this.moreButton?.nativeElement;
    if (!button || prevButtonTop === null) return;

    requestAnimationFrame(() => {
      const nextTop = button.getBoundingClientRect().top;
      const delta = nextTop - prevButtonTop;
      if (Math.abs(delta) < 1) return;
      window.scrollBy({top: delta, left: 0, behavior: 'smooth'});
    });
  }

  canAffordReward(item: MerchDto, nextQty: number): boolean {
    if (!this.merchService.isReward(item)) return true;
    const unitCost = Number(item.price ?? 0);
    const used = this.rewardPointsUsed(item.id);
    return used + unitCost * nextQty <= this.points;
  }

  private rewardPointsUsed(excludeId?: number): number {
    let total = 0;
    for (const [idKey, qty] of Object.entries(this.qty)) {
      const id = Number(idKey);
      if (excludeId === id) continue;
      const item = this.items.find((candidate) => candidate.id === id);
      if (!item || !this.merchService.isReward(item)) continue;
      total += Number(item.price ?? 0) * qty;
    }
    return total;
  }
}
