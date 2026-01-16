import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {MerchItem, MerchService, MerchTab} from "../../services/merch-and-rewards/merch.service";
import {ActivatedRoute, RouterLink} from "@angular/router";

type QtyById = Record<number, number>;
type BusyById = Record<number, boolean>;

@Component({
  selector: 'app-merch-page',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './merch.component.html',
  styleUrls: ['./merch.component.scss'],
})
export class MerchComponent implements OnInit {
  points = 0; // DEFAULT for test

  tab: MerchTab = 'ALL';

  loading = true;
  error: string | null = null;

  items: MerchItem[] = [];
  filtered: MerchItem[] = [];

  qty: QtyById = {};
  busy: BusyById = {};

  // "Show more" placeholder pagination
  visibleCount = 6;

  constructor(private readonly merchService: MerchService, private route: ActivatedRoute) {
  }

  ngOnInit(): void {
    this.loading = true;
    this.error = null;

    // Fake parallel calls (no backend)
    this.merchService.getPoints().subscribe({
      next: (p) => (this.points = p),
      error: () => (this.points = 0),
    });

    this.merchService.getMerch().subscribe({
      next: (items) => {
        this.items = items;
        this.applyFilter();
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load merch (placeholder).';
        this.loading = false;
      },
    });

    // start with empty cart (all add-to-cart states)
    this.merchService.getCart().subscribe({
      next: (cart) => {
        const map: QtyById = {};
        for (const c of cart) map[c.merchId] = c.quantity;
        this.qty = map;
      },
      error: () => {
        this.qty = {};
      },
    });

    this.route.queryParamMap.subscribe(p => {
      const t = p.get('tab');
      const v = p.get('visible');
      const pts = p.get('points');

      if (t === 'ALL' || t === 'MERCH' || t === 'REWARD') this.tab = t;
      if (v) this.visibleCount = Math.max(6, Number(v) || this.visibleCount);
      if (pts !== null) this.points = Number(pts) || 0;
    });
  }

  setTab(tab: MerchTab): void {
    this.tab = tab;
    this.visibleCount = 6;
    this.applyFilter();
  }

  applyFilter(): void {
    const all = this.items ?? [];
    if (this.tab === 'ALL') this.filtered = all;
    else if (this.tab === 'MERCH') this.filtered = all.filter((i) => i.kind === 'MERCH');
    else this.filtered = all.filter((i) => i.kind === 'REWARD');
  }

  visibleItems(): MerchItem[] {
    return this.filtered.slice(0, this.visibleCount);
  }

  showMore(): void {
    this.visibleCount = Math.min(this.visibleCount + 6, this.filtered.length);
  }

  getQty(id: number): number {
    return this.qty[id] ?? 0;
  }

  isBusy(id: number): boolean {
    return this.busy[id] === true;
  }

  canInc(item: MerchItem): boolean {
    return this.getQty(item.id) < item.availability;
  }

  canDec(item: MerchItem): boolean {
    return this.getQty(item.id) > 0;
  }

  addToCart(item: MerchItem): void {
    if (this.isBusy(item.id) || item.availability <= 0) return;

    this.busy[item.id] = true;
    this.merchService.add(item.id, 1).subscribe({
      next: () => {
        this.qty = {...this.qty, [item.id]: 1};
        this.busy[item.id] = false;
      },
      error: () => (this.busy[item.id] = false),
    });
  }

  inc(item: MerchItem): void {
    if (this.isBusy(item.id) || !this.canInc(item)) return;

    const nextQty = this.getQty(item.id) + 1;
    this.busy[item.id] = true;

    this.merchService.setQty(item.id, nextQty).subscribe({
      next: () => {
        this.qty = {...this.qty, [item.id]: nextQty};
        this.busy[item.id] = false;
      },
      error: () => (this.busy[item.id] = false),
    });
  }

  dec(item: MerchItem): void {
    if (this.isBusy(item.id) || !this.canDec(item)) return;

    const nextQty = this.getQty(item.id) - 1;
    this.busy[item.id] = true;

    const req$ = nextQty > 0 ? this.merchService.setQty(item.id, nextQty) : this.merchService.remove(item.id);

    req$.subscribe({
      next: () => {
        const copy = {...this.qty};
        if (nextQty > 0) copy[item.id] = nextQty;
        else delete copy[item.id];
        this.qty = copy;
        this.busy[item.id] = false;
      },
      error: () => (this.busy[item.id] = false),
    });
  }

  showLess(): void {
    this.visibleCount = 6;
  }
}
