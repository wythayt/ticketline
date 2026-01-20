import { Component, OnInit, DestroyRef, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Router } from '@angular/router';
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

    // TIME (for PERFORMANCES)
    date: new FormControl<string>('', { nonNullable: true }), // 'YYYY-MM-DD'
    time: new FormControl<string>('', { nonNullable: true }), // 'HH:mm'
  });


  constructor(private searchService: SearchService, private router: Router) {}

  ngOnInit(): void {
    const query$ = this.form.controls.query.valueChanges.pipe(
      startWith(this.form.controls.query.value),
      map((v) => (v ?? '').trim()),
      debounceTime(300),
      distinctUntilChanged()
    );

    // looking after query, and switch of EVENTS/PERFORMANCES
    combineLatest([query$, this.primaryMode$])
      .pipe(
        tap(() => {
          this.loading = true;
          this.error = null;
        }),
        switchMap(([q, mode]) => {
          if (mode === 'EVENTS') {
            return this.searchService.searchEvents({ query: q }).pipe(
              map((res) => ({ mode, res })),
              catchError((e) => {
                console.error(e);
                this.error = 'Search failed';
                return of({ mode, res: [] as any[] });
              })
            );
          }

          // PERFORMANCES: не грузим автоматически ничего
          return of({ mode, res: [] as any[] });
        }),
        tap(() => (this.loading = false)),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(({ mode, res }) => {
        if (mode === 'EVENTS') {
          this.events = (res ?? []) as EventSearchResultDto[];
          this.allEventsCache = this.events;
          this.allEventsCache = this.events;
        } else {
          // чтобы не было пустой страницы "старых" данных:
          this.events = [];
          // НЕ трогаем this.performances здесь
        }
      });

  }

  getEventDescription(eventName: string): string {
    const e = this.allEventsCache.find(x => (x.title ?? '').toLowerCase() === (eventName ?? '').toLowerCase());
    return e?.description ?? '';
  }

  setPrimaryMode(m: PrimaryMode) {
    this.primaryMode = m;
    this.primaryMode$.next(m);

    // чтобы PERFORMANCES не были пустыми
    this.runSearchWithCriteria();
  }


  toggleAdvanced() {
    this.showAdvancedFilters = !this.showAdvancedFilters;
  }

  submit() {
    this.triggerSearch();
  }

  clear() {
    //clear button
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
    this.triggerSearch();
  }

  searchByOrganization(name?: string) {
    if (!name) return;
    this.form.patchValue({ query: name });
    this.triggerSearch();
  }

  toggleFilter(f: FilterKey) {
    if (this.activeFilters.has(f)) this.activeFilters.delete(f);
    else this.activeFilters.add(f);

    // пока фильтры не подключены к criteria — просто перезапустим поиск
    this.triggerSearch();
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
    this.runSearchWithCriteria();
  }

  clearFiltersOnly() {
    // сбрасываем только фильтры (не строку поиска)
    this.form.patchValue({
      minPrice: null,
      maxPrice: null,
      categories: [],
      city: '',
      venue: '',
      date: '',
      time: '',
    });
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

          // ===== LOCATION (local) =====
          if (this.activeFilters.has('LOCATION')) {
            const city = this.form.controls.city.value.trim().toLowerCase();
            const venue = this.form.controls.venue.value.trim().toLowerCase();

            if (city) {
              events = events.filter(e =>
                ((e?.city ?? e?.location?.city ?? '').toString().toLowerCase()).includes(city)
              );
            }

            if (venue) {
              events = events.filter(e =>
                ((e?.venue ?? e?.location?.venue ?? '').toString().toLowerCase()).includes(venue)
              );
            }
          }

          // ===== PRICE (local) =====
          if (this.activeFilters.has('PRICE')) {
            const minPrice = this.form.controls.minPrice.value;
            const maxPrice = this.form.controls.maxPrice.value;

            // выбери правильное поле цены для EventDto:
            // fromPrice / minPrice / priceFrom — я сделал мягко с fallback
            const getFromPrice = (e: any): number | null => {
              const v = e?.fromPrice ?? e?.minPrice ?? e?.priceFrom ?? null;
              return typeof v === 'number' ? v : (v != null ? Number(v) : null);
            };

            if (minPrice != null) {
              events = events.filter(e => {
                const p = getFromPrice(e);
                return p != null && p >= minPrice;
              });
            }

            if (maxPrice != null) {
              events = events.filter(e => {
                const p = getFromPrice(e);
                return p != null && p <= maxPrice;
              });
            }
          }

          // ===== TIME (intersection with performances) =====
          const date = this.form.controls.date.value.trim();
          const time = this.form.controls.time.value.trim();
          const hasTimeFilter = (this.activeFilters.has('TIME')) && (!!date || !!time);

          if (!hasTimeFilter) {
            this.events = events as any;
            this.performances = [];
            this.loading = false;
            return;
          }

          const pCriteria: any = {query: q};
          if (date) pCriteria.date = date;
          if (time) pCriteria.time = time;

          this.searchService.searchPerformances(pCriteria).subscribe({
            next: (perfs) => {
              const matchingEventNames = new Set(
                (perfs ?? []).map((p: any) => (p.eventName ?? '').toLowerCase())
              );

              this.events = events.filter(e =>
                matchingEventNames.has((e.title ?? '').toLowerCase())
              ) as any;

              this.performances = [];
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

        // ===== LOCATION (local) =====
        if (this.activeFilters.has('LOCATION')) {
          const city = this.form.controls.city.value.trim().toLowerCase();
          const venue = this.form.controls.venue.value.trim().toLowerCase();

          if (city) {
            events = events.filter(e =>
              ((e?.city ?? e?.location?.city ?? '').toString().toLowerCase()).includes(city)
            );
          }
          if (venue) {
            events = events.filter(e =>
              ((e?.venue ?? e?.location?.venue ?? '').toString().toLowerCase()).includes(venue)
            );
          }
        }

        // ===== PRICE (local) =====
        if (this.activeFilters.has('PRICE')) {
          const minPrice = this.form.controls.minPrice.value;
          const maxPrice = this.form.controls.maxPrice.value;

          const getFromPrice = (e: any): number | null => {
            const v = e?.fromPrice ?? e?.minPrice ?? e?.priceFrom ?? null;
            return typeof v === 'number' ? v : (v != null ? Number(v) : null);
          };

          if (minPrice != null) {
            events = events.filter(e => {
              const p = getFromPrice(e);
              return p != null && p >= minPrice;
            });
          }
          if (maxPrice != null) {
            events = events.filter(e => {
              const p = getFromPrice(e);
              return p != null && p <= maxPrice;
            });
          }
        }


        const eventIds = (events ?? [])
          .map(e => e?.id ?? e?.eventId)        // <-- ВАЖНО: проверь поле ID в твоём EventDto
          .filter((id: any) => id != null);

        // если ничего не нашли — просто очищаем список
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
            console.log('RAW perfs from backend:', perfs);
            console.log('RAW count:', (perfs ?? []).length);
            console.log('fromPrice values:', (perfs ?? []).map(p => p.fromPrice));

            let list = (perfs ?? []) as PerformanceResultDto[];

            // ✅ FRONT price-filter by performance.fromPrice (not standingPrice)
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

  protected readonly HTMLInputElement = HTMLInputElement;
}
