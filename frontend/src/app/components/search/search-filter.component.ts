import { Component, OnInit, DestroyRef, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ActivatedRoute, Router } from '@angular/router';
import { HighlightPipe } from '../../pipes/highlight.pipe';
import { SearchService} from '../../services/search.service';
import {
  BehaviorSubject,
  combineLatest,
  debounceTime,
  distinctUntilChanged,
  map,
  startWith,
  switchMap,
  tap,
  catchError,
  of,
} from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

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

export interface EventSearchResultDto {
  id: number;
  title: string;
  description?: string;
  category?: string;
  image?: string;
  organizationName?: string;
  fromPrice?: number;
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

  performances: PerformanceResultDto[] = [];
  allEventsCache: EventSearchResultDto[] = [];

  events: EventSearchResultDto[] = [];


  loading = false;
  error: string | null = null;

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

    // PRICE
    minPrice: new FormControl<number | null>(null),
    maxPrice: new FormControl<number | null>(null),

    // CATEGORY
    categories: new FormControl<string[]>([], { nonNullable: true }),

    // LOCATION
    city: new FormControl<string>('', { nonNullable: true }),
    venue: new FormControl<string>('', { nonNullable: true }),

    // TIME
    date: new FormControl<string>('', { nonNullable: true }),
    time: new FormControl<string>('', { nonNullable: true }),
  });


  constructor(private searchService: SearchService, private router: Router, private route: ActivatedRoute) {}

  ngOnInit(): void {

    this.route.queryParamMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((pm) => {
        // mode
        const mode = (pm.get('mode') as PrimaryMode) ?? 'EVENTS';
        this.primaryMode = mode;
        this.primaryMode$.next(mode);

        // active filters
        const af = (pm.get('af') ?? '').split(',').filter(Boolean) as FilterKey[];
        this.activeFilters = new Set<FilterKey>(af);

        // form values
        const q = pm.get('q') ?? '';
        const city = pm.get('city') ?? '';
        const venue = pm.get('venue') ?? '';
        const date = pm.get('date') ?? '';
        const time = pm.get('time') ?? '';

        const minPrice = pm.get('min') != null ? Number(pm.get('min')) : null;
        const maxPrice = pm.get('max') != null ? Number(pm.get('max')) : null;

        const categories = pm.getAll('cat'); // cat=THEATER&cat=SPORTS ...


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

    const liveQuery$ = this.form.controls.query.valueChanges.pipe(
      startWith(this.form.controls.query.value),
      map(v => (v ?? '').trim()),
      debounceTime(300),
      distinctUntilChanged(),
      takeUntilDestroyed(this.destroyRef)
    );

    combineLatest([liveQuery$, this.primaryMode$])
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        // живой поиск — только по query/mode
        // URL можно обновлять, но лучше replace=true, чтобы history не засорять
        this.persistStateToUrl(true);
        this.runSearchWithCriteria();
      });

  }

  getEventDescription(eventName: string): string {
    const e = this.allEventsCache.find(x => (x.title ?? '').toLowerCase() === (eventName ?? '').toLowerCase());
    return e?.description ?? '';
  }

  setPrimaryMode(m: PrimaryMode) {
    this.primaryMode = m;
    this.primaryMode$.next(m);


    this.runSearchWithCriteria();
  }


  toggleAdvanced() {
    this.showAdvancedFilters = !this.showAdvancedFilters;
  }

  submit() {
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
    this.persistStateToUrl();
    this.triggerSearch();
  }

  searchByOrganization(name?: string) {
    if (!name) return;
    this.form.patchValue({ query: name });
    this.persistStateToUrl(false);
    this.runSearchWithCriteria();
  }

  toggleFilter(f: FilterKey) {
    if (this.activeFilters.has(f)) this.activeFilters.delete(f);
    else this.activeFilters.add(f);
  }

  private triggerSearch() {
    const q = this.form.controls.query.value.trim();
    this.form.controls.query.setValue(q);
  }

  formatTime(t?: string): string {
    if (!t) return '';
    return t.length >= 5 ? t.slice(0,5) : t; // "19:30:00" -> "19:30"
  }

  getEventOrganization(eventName: string): string {
    const e = this.allEventsCache.find(
      x => (x.title ?? '').toLowerCase() === (eventName ?? '').toLowerCase()
    );
    return e?.organizationName ?? '';
  }

  protected readonly String = String;


  applyFilters() {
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
    this.persistStateToUrl();
    this.runSearchWithCriteria();
  }

  private runSearchWithCriteria() {
    const q = this.form.controls.query.value.trim();

    this.loading = true;
    this.error = null;

    if (this.primaryMode === 'EVENTS') {
      const criteria: any = {query: q};

      this.searchService.searchEvents(criteria).subscribe({
        next: (eventsRes) => {
          let events = (eventsRes ?? []) as any[];
          this.allEventsCache = events; // важно для описаний/категорий

          // ===== CATEGORY (local) =====
          if (this.activeFilters.has('CATEGORY')) {
            const cats = this.form.controls.categories.value;
            if (cats?.length) {
              events = events.filter(e => cats.includes((e?.category ?? '').toString()));
            }
          }

          // ===== INTERSECT WITH PERFORMANCES for LOCATION / TIME / PRICE =====
          const date = this.form.controls.date.value.trim();
          const time = this.form.controls.time.value.trim();
          const city = this.form.controls.city.value.trim();
          const venue = this.form.controls.venue.value.trim();
          const minPrice = this.form.controls.minPrice.value;
          const maxPrice = this.form.controls.maxPrice.value;

          const hasTimeFilter =
            this.activeFilters.has('TIME') && (!!date || !!time);

          const hasLocationFilter =
            this.activeFilters.has('LOCATION') && (!!city || !!venue);

          const hasPriceFilter =
            this.activeFilters.has('PRICE') && (minPrice != null || maxPrice != null);


          if (!hasTimeFilter && !hasLocationFilter && !hasPriceFilter) {
            this.events = events as any;
            this.performances = [];
            this.loading = false;
            return;
          }


          if (!events.length) {
            this.events = [];
            this.performances = [];
            this.loading = false;
            return;
          }

          const body: any = {
            eventIds: events.map(e => e.id),
          };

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

          this.searchService.searchPerformancesByEventIds(body).subscribe({
            next: (perfs) => {
              let list = (perfs ?? []) as PerformanceResultDto[];

              if (hasPriceFilter) {
                const min = minPrice;
                const max = maxPrice;

                const inRange = (p?: number) => {
                  if (p == null || Number.isNaN(p)) return false;
                  if (min != null && p < min) return false;
                  if (max != null && p > max) return false;
                  return true;
                };

                list = list.filter(p => inRange(p.fromPrice));
              }

              const matchingEventIds = new Set(list.map(p => (p as any).eventId));
              this.events = events.filter(e => matchingEventIds.has(e.id)) as any;
              this.performances = [];
              this.loading = false;
            },
            error: (e) => {
              console.error(e);
              this.error = 'Search failed';
              this.loading = false;
            }
          });

          return;
        },

        error: (e) => {
          console.error(e);
          this.error = 'Search failed';
          this.loading = false;
        }
      });

      return;
    }

    // PERFORMANCES

    const eventsCriteria: any = {query: q};

    this.searchService.searchEvents(eventsCriteria).subscribe({
      next: (eventsRes) => {
        let events = (eventsRes ?? []) as any[];
        this.allEventsCache = events;


        if (this.activeFilters.has('CATEGORY')) {
          const cats = this.form.controls.categories.value;
          if (cats?.length) {
            events = events.filter(e => cats.includes((e?.category ?? '').toString()));
          }
        }

        const eventIds = (events ?? [])
          .map(e => e?.id ?? e?.eventId)        // <-- ВАЖНО: проверь поле ID в твоём EventDto
          .filter((id: any) => id != null);

        if (!eventIds.length) {
          this.performances = [];
          this.events = [];
          this.loading = false;
          return;
        }

        const body: any = {eventIds};

        if (this.activeFilters.has('TIME')) {
          const date = this.form.controls.date.value.trim();
          const time = this.form.controls.time.value.trim();
          if (date) body.date = date;
          if (time) body.time = time;
        }

        if (this.activeFilters.has('LOCATION')) {
          const city = this.form.controls.city.value.trim();
          const venue = this.form.controls.venue.value.trim();
          if (city) body.city = city;
          if (venue) body.venue = venue;
        }


        this.searchService.searchPerformancesByEventIds(body).subscribe({
          next: (perfs) => {
            //console.log('RAW perfs from backend:', perfs);
            //console.log('RAW count:', (perfs ?? []).length);
            //console.log('fromPrice values:', (perfs ?? []).map(p => p.fromPrice));

            let list = (perfs ?? []) as PerformanceResultDto[];

            // FRONT price-filter by performance.fromPrice (not standingPrice)
            if (this.activeFilters.has('PRICE')) {
              const min = this.form.controls.minPrice.value;
              const max = this.form.controls.maxPrice.value;

              const inRange = (p?: number) => {
                if (p == null || Number.isNaN(p)) return false;
                if (min != null && p < min) return false;
                if (max != null && p > max) return false;
                return true;
              };

              list = list.filter(p => inRange(p.fromPrice));
            }

            const norm = (s?: string) =>
              (s ?? '').toLowerCase().trim().replace(/\s+/g, ' ');

            list.sort((a, b) =>
              norm(a.eventName).localeCompare(norm(b.eventName)) ||
              String(a.date).localeCompare(String(b.date)) ||
              String(a.time).localeCompare(String(b.time))
            );

            this.performances = list;
            this.events = [];
            this.loading = false;
          },
          error: (e) => {
            console.error(e);
            this.error = 'Search failed';
            this.loading = false;
          }
        });

      },
      error: (e) => {
        console.error(e);
        this.error = 'Search failed';
        this.loading = false;
      }
    });

    return;
  }

    onCategoryToggle(category: string, checked: boolean) {
    const current = this.form.controls.categories.value ?? [];

    if (checked) {
      if (!current.includes(category)) {
        this.form.controls.categories.setValue([...current, category]);
      }
    } else {
      this.form.controls.categories.setValue(current.filter(c => c !== category));
    }
  }

  getEventCategory(eventName: string): string {
    const e = this.allEventsCache.find(
      x => (x.title ?? '').toLowerCase() === (eventName ?? '').toLowerCase()
    );
    return (e as any)?.category ?? '';
  }


  goToPerformanceTickets(perf: PerformanceResultDto) {
    this.router.navigate(['/seatmap', perf.performanceId]);
  }

  private fetchEventsCacheForQuery(q: string) {
    return this.searchService.searchEvents({ query: q }).pipe(
      tap((events) => this.allEventsCache = events ?? []),
      catchError((e) => {
        console.error(e);
        this.allEventsCache = [];
        return of([] as EventSearchResultDto[]);
      })
    );
  }

  private norm(s?: string): string {
    return (s ?? '').toLowerCase().trim().replace(/\s+/g, ' ');
  }

  private buildCategoryMap(events: any[]): Map<string, string> {
    const m = new Map<string, string>();
    for (const e of events ?? []) {
      m.set(this.norm(e?.title), (e?.category ?? '').toString());
    }
    return m;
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
    };

    queryParams.cat = (v.categories?.length ? v.categories : null);

    this.router.navigate([], {
      relativeTo: this.route,
      queryParams,
      queryParamsHandling: '',
      replaceUrl: replace,
    });
  }

  protected readonly HTMLInputElement = HTMLInputElement;
}
