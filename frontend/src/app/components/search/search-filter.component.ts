import { Component, DestroyRef, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import {
  BehaviorSubject,
  combineLatest,
  debounceTime,
  distinctUntilChanged,
  forkJoin,
  map,
  of,
  startWith,
  switchMap,
} from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import { HighlightPipe } from '../../pipes/highlight.pipe';
import { SearchService, Page, EventSearchResultDto, PerformancesByEventIdsRequest } from '../../services/search.service';

type PrimaryMode = 'EVENTS' | 'PERFORMANCES';
type FilterKey = 'PRICE' | 'CATEGORY' | 'LOCATION' | 'TIME';

export interface PerformanceResultDto {
  performanceId: number;
  eventId: number;
  eventName: string;

  date: string;
  time: string;

  city: string;
  venue: string;

  venueType?: string;
  fromPrice?: number;
  availability?: number;
}

@Component({
  selector: 'app-search-filter',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule, HighlightPipe],
  templateUrl: './search-filter.component.html',
  styleUrls: ['./search-filter.component.scss'],
})
export class SearchFilterComponent implements OnInit {
  private destroyRef = inject(DestroyRef);

  primaryMode: PrimaryMode = 'EVENTS';
  private primaryMode$ = new BehaviorSubject<PrimaryMode>(this.primaryMode);

  showAdvancedFilters = false;
  activeFilters = new Set<FilterKey>();

  events: EventSearchResultDto[] = [];
  performances: PerformanceResultDto[] = [];

  allEventsCache: EventSearchResultDto[] = [];

  loading = false;
  error: string | null = null;

  pageIndex = 0;
  pageSize = 9;
  totalPages = 1;
  totalElements = 0;

  categoryOptions = [
    'CONCERT',
    'THEATER',
    'SPORTS',
    'COMEDY',
    'FESTIVAL',
    'EXHIBITION',
    'OTHER',
  ];

  form = new FormGroup({
    query: new FormControl<string>('', { nonNullable: true }),

    minPrice: new FormControl<number | null>(null),
    maxPrice: new FormControl<number | null>(null),

    categories: new FormControl<string[]>([], { nonNullable: true }),

    city: new FormControl<string>('', { nonNullable: true }),
    venue: new FormControl<string>('', { nonNullable: true }),

    date: new FormControl<string>('', { nonNullable: true }),
    time: new FormControl<string>('', { nonNullable: true }),
  });

  constructor(
    private readonly searchService: SearchService,
    private readonly router: Router,
    private readonly route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    // URL -> state -> search (single source of truth)
    this.route.queryParamMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((pm) => {
        const nextMode = (pm.get('mode') as PrimaryMode) ?? 'EVENTS';
        const modeChanged = nextMode !== this.primaryMode;

        this.primaryMode = nextMode;
        if (modeChanged) this.primaryMode$.next(nextMode);

        const af = (pm.get('af') ?? '').split(',').filter(Boolean) as FilterKey[];
        this.activeFilters = new Set<FilterKey>(af);

        const parsedPage = pm.get('page') != null ? Number(pm.get('page')) : 0;
        const parsedSize = pm.get('size') != null ? Number(pm.get('size')) : this.pageSize;

        this.pageIndex = Number.isFinite(parsedPage) && parsedPage >= 0 ? parsedPage : 0;
        this.pageSize = Number.isFinite(parsedSize) && parsedSize > 0 ? parsedSize : this.pageSize;

        const q = pm.get('q') ?? '';
        const city = pm.get('city') ?? '';
        const venue = pm.get('venue') ?? '';
        const date = pm.get('date') ?? '';
        const time = pm.get('time') ?? '';

        const minPrice = pm.get('min') != null ? Number(pm.get('min')) : null;
        const maxPrice = pm.get('max') != null ? Number(pm.get('max')) : null;

        const categories = pm.getAll('cat');

        this.form.patchValue(
          {
            query: q,
            city,
            venue,
            date,
            time,
            minPrice: Number.isFinite(minPrice as any) ? minPrice : null,
            maxPrice: Number.isFinite(maxPrice as any) ? maxPrice : null,
            categories: categories.length ? categories : [],
          },
          { emitEvent: false }
        );

        this.runSearchWithCriteria();
      });

    // Live query changes -> update URL only (no direct search)
    const liveQuery$ = this.form.controls.query.valueChanges.pipe(
      startWith(this.form.controls.query.value),
      map((v) => (v ?? '').trim()),
      debounceTime(300),
      distinctUntilChanged(),
      takeUntilDestroyed(this.destroyRef)
    );

    combineLatest([liveQuery$, this.primaryMode$])
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.pageIndex = 0;
        this.persistStateToUrl(true);
      });
  }

  setPrimaryMode(m: PrimaryMode) {
    if (m === this.primaryMode) return;
    this.primaryMode = m;
    this.primaryMode$.next(m);
    this.pageIndex = 0;
    this.persistStateToUrl(true);
  }

  toggleAdvanced() {
    this.showAdvancedFilters = !this.showAdvancedFilters;
  }

  submit() {
    this.pageIndex = 0;
    this.persistStateToUrl();
  }

  clear() {
    this.form.reset({
      query: '',
      minPrice: null,
      maxPrice: null,
      categories: [],
      city: '',
      venue: '',
      date: '',
      time: '',
    });
    this.pageIndex = 0;
    this.persistStateToUrl();
  }

  applyFilters() {
    this.pageIndex = 0;
    this.persistStateToUrl();
  }

  clearFiltersOnly() {
    this.form.patchValue({
      minPrice: null,
      maxPrice: null,
      categories: [],
      city: '',
      venue: '',
      date: '',
      time: '',
    });
    this.pageIndex = 0;
    this.persistStateToUrl();
  }

  searchByOrganization(name?: string) {
    if (!name) return;
    this.form.patchValue({ query: name });
    this.pageIndex = 0;
    this.persistStateToUrl(true);
  }

  toggleFilter(f: FilterKey) {
    if (this.activeFilters.has(f)) this.activeFilters.delete(f);
    else this.activeFilters.add(f);
  }

  prevPage(): void {
    if (this.pageIndex <= 0) return;
    this.pageIndex--;
    this.persistStateToUrl(true);
  }

  nextPage(): void {
    if (this.pageIndex + 1 >= this.totalPages) return;
    this.pageIndex++;
    this.persistStateToUrl(true);
  }

  onCategoryToggle(category: string, checked: boolean) {
    const current = this.form.controls.categories.value ?? [];
    if (checked) {
      if (!current.includes(category)) this.form.controls.categories.setValue([...current, category]);
    } else {
      this.form.controls.categories.setValue(current.filter((c) => c !== category));
    }
  }

  formatTime(t?: string): string {
    if (!t) return '';
    return t.length >= 5 ? t.slice(0, 5) : t;
  }

  getEventDescription(eventName: string): string {
    const e = this.allEventsCache.find(
      (x) => (x.title ?? '').toLowerCase() === (eventName ?? '').toLowerCase()
    );
    return e?.description ?? '';
  }

  getEventOrganization(eventName: string): string {
    const e = this.allEventsCache.find(
      (x) => (x.title ?? '').toLowerCase() === (eventName ?? '').toLowerCase()
    );
    return e?.organizationName ?? '';
  }

  goToPerformanceTickets(perf: PerformanceResultDto) {
    this.router.navigate(['/seatmap', perf.performanceId]);
  }

  protected readonly String = String;

  private runSearchWithCriteria(): void {
    this.loading = true;
    this.error = null;

    this.events = [];
    this.performances = [];

    const q = this.form.controls.query.value.trim();
    const cats = this.form.controls.categories.value ?? [];

    const date = this.form.controls.date.value.trim();
    const time = this.form.controls.time.value.trim();
    const city = this.form.controls.city.value.trim();
    const venue = this.form.controls.venue.value.trim();
    const minPrice = this.form.controls.minPrice.value;
    const maxPrice = this.form.controls.maxPrice.value;

    const hasTimeFilter = this.activeFilters.has('TIME') && (!!date || !!time);
    const hasLocationFilter = this.activeFilters.has('LOCATION') && (!!city || !!venue);
    const hasPriceFilter = this.activeFilters.has('PRICE') && (minPrice != null || maxPrice != null);

    if (this.primaryMode === 'EVENTS') {
      // If only query+category -> use backend paging (fast).
      // If TIME/LOCATION/PRICE -> need intersection via performances/by-event-ids -> local paging.

      const needsIntersection = hasTimeFilter || hasLocationFilter || hasPriceFilter;

      if (!needsIntersection) {
        // Server-side paging, but backend supports only ONE category.
        // If multiple categories selected, merge pages is not possible correctly with server paging,
        // so we fall back to "fetch all categories and local paginate".
        if (this.activeFilters.has('CATEGORY') && cats.length > 1) {
          this.fetchEventsForCategoriesAllPages(q, cats).subscribe({
            next: (all) => {
              const unique = this.uniqueEventsById(all);
              this.applyLocalEventsPage(unique);
              this.loading = false;
            },
            error: (e) => {
              console.error(e);
              this.error = 'Search failed';
              this.loading = false;
              this.totalElements = 0;
              this.totalPages = 1;
            },
          });
          return;
        }

        const criteria: any = { query: q };
        if (this.activeFilters.has('CATEGORY') && cats.length === 1) {
          criteria.category = cats[0];
        }

        this.searchService.searchEvents(criteria, this.pageIndex, this.pageSize).subscribe({
          next: (page: Page<EventSearchResultDto>) => {
            this.events = Array.isArray(page?.content) ? page.content : [];
            this.performances = [];

            this.allEventsCache = this.events;

            this.totalElements = Number.isFinite(page?.totalElements) ? page.totalElements : this.events.length;
            this.totalPages = Number.isFinite(page?.totalPages) ? page.totalPages : 1;
            this.pageIndex = Number.isFinite(page?.number) ? page.number : this.pageIndex;
            this.pageSize = Number.isFinite(page?.size) ? page.size : this.pageSize;

            this.loading = false;
          },
          error: (e) => {
            console.error(e);
            this.error = 'Search failed';
            this.loading = false;
            this.totalElements = 0;
            this.totalPages = 1;
          },
        });

        return;
      }

      // Intersection path (correct filtering for TIME/LOCATION/PRICE)
      // 1) Fetch ALL matching events (query + category selections) across all pages
      // 2) Call performancesByEventIds with filters
      // 3) Keep only events with at least one performance
      // 4) Local paginate

      this.fetchEventsForCategoriesAllPages(q, this.activeFilters.has('CATEGORY') ? cats : []).pipe(
        switchMap((eventsAll) => {
          const eventsUnique = this.uniqueEventsById(eventsAll);
          this.allEventsCache = eventsUnique;

          const eventIds = eventsUnique.map((e) => e.id).filter((id) => id != null);
          if (!eventIds.length) return of({ eventsFiltered: [] as EventSearchResultDto[] });

          const body: PerformancesByEventIdsRequest = { eventIds };

          if (hasTimeFilter) {
            if (date) body.date = date;
            if (time) body.time = time;
          }
          if (hasLocationFilter) {
            if (city) body.city = city;
            if (venue) body.venue = venue;
          }
          if (hasPriceFilter) {
            if (minPrice != null) body.minPrice = minPrice;
            if (maxPrice != null) body.maxPrice = maxPrice;
          }

          return this.searchService.searchPerformancesByEventIds(body).pipe(
            map((perfs) => {
              const ids = new Set((perfs ?? []).map((p: any) => p.eventId));
              const filtered = eventsUnique.filter((e) => ids.has(e.id));
              return { eventsFiltered: filtered };
            })
          );
        })
      ).subscribe({
        next: ({ eventsFiltered }) => {
          this.applyLocalEventsPage(eventsFiltered);
          this.performances = [];
          this.loading = false;
        },
        error: (e) => {
          console.error(e);
          this.error = 'Search failed';
          this.loading = false;
          this.totalElements = 0;
          this.totalPages = 1;
        },
      });

      return;
    }

    // PERFORMANCES MODE
    // Correct filtering (category/time/location/price) without changing backend:
    // - get all events by query (+ category selections) to get eventIds
    // - call /performances/by-event-ids with filters
    // - local paginate (backend endpoint returns List)

    this.fetchEventsForCategoriesAllPages(q, this.activeFilters.has('CATEGORY') ? cats : []).pipe(
      switchMap((eventsAll) => {
        const eventsUnique = this.uniqueEventsById(eventsAll);
        this.allEventsCache = eventsUnique;

        const eventIds = eventsUnique.map((e) => e.id).filter((id) => id != null);
        if (!eventIds.length) return of([] as PerformanceResultDto[]);

        const body: PerformancesByEventIdsRequest = { eventIds };

        if (hasTimeFilter) {
          if (date) body.date = date;
          if (time) body.time = time;
        }
        if (hasLocationFilter) {
          if (city) body.city = city;
          if (venue) body.venue = venue;
        }
        if (hasPriceFilter) {
          if (minPrice != null) body.minPrice = minPrice;
          if (maxPrice != null) body.maxPrice = maxPrice;
        }

        return this.searchService.searchPerformancesByEventIds(body) as any;
      })
    ).subscribe({
      next: (allPerfs: PerformanceResultDto[]) => {
        const list = Array.isArray(allPerfs) ? allPerfs : [];

        // Stable sort for grouping output
        const norm = (s?: string) => (s ?? '').toLowerCase().trim().replace(/\s+/g, ' ');
        list.sort(
          (a, b) =>
            norm(a.eventName).localeCompare(norm(b.eventName)) ||
            String(a.date).localeCompare(String(b.date)) ||
            String(a.time).localeCompare(String(b.time))
        );

        this.applyLocalPerformancesPage(list);
        this.events = [];
        this.loading = false;
      },
      error: (e) => {
        console.error(e);
        this.error = 'Search failed';
        this.loading = false;
        this.totalElements = 0;
        this.totalPages = 1;
      },
    });
  }

  private fetchEventsForCategoriesAllPages(query: string, categories: string[]) {
    // Backend supports ONE category in EventSearchDto.
    // If no categories selected -> fetch all pages once.
    // If one category -> fetch all pages for that category.
    // If multiple categories -> fetch all pages per category and merge.

    const cats = (categories ?? []).filter(Boolean);

    if (!cats.length) {
      return this.fetchAllEventPages({ query });
    }

    const calls = cats.map((c) => this.fetchAllEventPages({ query, category: c }));
    return forkJoin(calls).pipe(map((chunks) => chunks.flat()));
  }

  private fetchAllEventPages(criteria: any) {
    // Fetch first page to know totalPages, then fetch remaining pages and concat.
    const pageSize = 200;

    return this.searchService.searchEvents(criteria, 0, pageSize).pipe(
      switchMap((first: Page<EventSearchResultDto>) => {
        const firstContent = Array.isArray(first?.content) ? first.content : [];
        const totalPages = Number.isFinite(first?.totalPages) ? first.totalPages : 1;

        if (totalPages <= 1) return of(firstContent);

        const restCalls = [];
        for (let p = 1; p < totalPages; p++) {
          restCalls.push(this.searchService.searchEvents(criteria, p, pageSize));
        }

        return forkJoin(restCalls).pipe(
          map((pages) => {
            const rest = pages.flatMap((pg) => (Array.isArray(pg?.content) ? pg.content : []));
            return [...firstContent, ...rest];
          })
        );
      })
    );
  }

  private uniqueEventsById(list: EventSearchResultDto[]): EventSearchResultDto[] {
    const mapById = new Map<number, EventSearchResultDto>();
    for (const e of list ?? []) {
      if (e?.id == null) continue;
      if (!mapById.has(e.id)) mapById.set(e.id, e);
    }
    return Array.from(mapById.values());
  }

  private applyLocalEventsPage(all: EventSearchResultDto[]) {
    const safe = Array.isArray(all) ? all : [];

    this.totalElements = safe.length;
    this.totalPages = Math.max(1, Math.ceil(this.totalElements / this.pageSize));

    if (this.pageIndex >= this.totalPages) {
      this.pageIndex = this.totalPages - 1;
      this.persistStateToUrl(true);
    }

    const start = this.pageIndex * this.pageSize;
    const end = start + this.pageSize;

    this.events = safe.slice(start, end);
    this.allEventsCache = safe;
  }

  private applyLocalPerformancesPage(all: PerformanceResultDto[]) {
    const safe = Array.isArray(all) ? all : [];

    this.totalElements = safe.length;
    this.totalPages = Math.max(1, Math.ceil(this.totalElements / this.pageSize));

    if (this.pageIndex >= this.totalPages) {
      this.pageIndex = this.totalPages - 1;
      this.persistStateToUrl(true);
    }

    const start = this.pageIndex * this.pageSize;
    const end = start + this.pageSize;

    this.performances = safe.slice(start, end);
  }

  private persistStateToUrl(replace = true) {
    const v = this.form.getRawValue();

    const queryParams: any = {
      mode: this.primaryMode,
      af: Array.from(this.activeFilters).join(','),

      q: v.query?.trim() || null,

      city: v.city?.trim() || null,
      venue: v.venue?.trim() || null,

      date: v.date?.trim() || null,
      time: v.time?.trim() || null,

      min: v.minPrice ?? null,
      max: v.maxPrice ?? null,

      page: this.pageIndex,
      size: this.pageSize,
    };

    queryParams.cat = v.categories?.length ? v.categories : null;

    this.router.navigate([], {
      relativeTo: this.route,
      queryParams,
      queryParamsHandling: '',
      replaceUrl: replace,
    });
  }
}
