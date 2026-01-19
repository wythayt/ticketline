import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, NavigationEnd, Router, RouterLink} from '@angular/router';
import {filter, Subject, takeUntil} from 'rxjs';
import {MerchDto, MerchService, MerchTab} from '../../services/merch-and-rewards/merch.service';
import {UserAuthService} from '../../services/user-auth/user-auth.service';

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

  private readonly destroy$ = new Subject<void>();

  constructor(
    protected readonly merchService: MerchService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly authService: UserAuthService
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
    const cost = Number(item.price ?? 0);
    return this.points >= cost;
  }

  canAdd(item: MerchDto): boolean {
    if (this.isBusy(item.id)) return false;
    if (this.stock(item) <= 0) return false;
    if (this.getQty(item.id) > 0) return true;
    return this.hasEnoughPoints(item);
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

  showMore(): void {
    this.visibleCount = Math.min(this.visibleCount + 6, this.filtered.length);
  }

  showLess(): void {
    this.visibleCount = 6;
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
    return this.getQty(item.id) < this.stock(item);
  }

  canDec(item: MerchDto): boolean {
    return this.getQty(item.id) > 0;
  }

  addToCart(item: MerchDto): void {
    if (!this.canAdd(item)) return;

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
          },
          error: () => {
            this.qty = {...this.qty, [item.id]: 1};
            this.busy[item.id] = false;
            this.refreshPoints();
          }
        });
      },
      error: () => (this.busy[item.id] = false),
    });
  }

  inc(item: MerchDto): void {
    if (this.isBusy(item.id) || !this.canInc(item)) return;

    const nextQty = this.getQty(item.id) + 1;
    this.busy[item.id] = true;

    this.merchService.setQty(item.id, nextQty).subscribe({
      next: () => {
        this.qty = {...this.qty, [item.id]: nextQty};
        this.busy[item.id] = false;
        this.refreshPoints();
      },
      error: () => (this.busy[item.id] = false),
    });
  }

  dec(item: MerchDto): void {
    if (this.isBusy(item.id) || !this.canDec(item)) return;

    const nextQty = this.getQty(item.id) - 1;
    this.busy[item.id] = true;

    if (nextQty > 0) {
      this.merchService.setQty(item.id, nextQty).subscribe({
        next: () => {
          this.qty = {...this.qty, [item.id]: nextQty};
          this.busy[item.id] = false;
          this.refreshPoints();
        },
        error: () => (this.busy[item.id] = false),
      });
      return;
    }

    const cartItemId = this.cartIdByMerchId[item.id];
    if (!cartItemId) {
      this.reloadCart();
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
      },
      error: () => (this.busy[item.id] = false),
    });
  }

  priceText(item: MerchDto): string {
    return this.merchService.formatPrice(item);
  }

  imageUrl(item: MerchDto): string | null {
    return this.merchService.merchImageUrl(item.imageId);
  }
}
