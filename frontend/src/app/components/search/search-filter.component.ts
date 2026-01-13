import { Component, OnInit, DestroyRef, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HighlightPipe } from '../../pipes/highlight.pipe';
import { SearchService, EventDto, PerformanceSearchDto } from '../../services/search.service';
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

  events: EventDto[] = [];
  performances: PerformanceResultDto[] = [];
  allEventsCache: EventDto[] = [];

  loading = false;
  error: string | null = null;

  form = new FormGroup({
    query: new FormControl<string>('', { nonNullable: true }),
  });

  constructor(private searchService: SearchService) {}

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

          //SearchService: searchPerformances(criteria: PerformanceSearchDto)
          const criteria: PerformanceSearchDto = { query: q };
          return this.searchService.searchPerformances(criteria).pipe(
            map((res) => ({ mode, res })),
            catchError((e) => {
              console.error(e);
              this.error = 'Search failed';
              return of({ mode, res: [] as any[] });
            })
          );
        }),
        tap(() => (this.loading = false)),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(({ mode, res }) => {
        if (mode === 'EVENTS') {
          this.events = (res ?? []) as EventDto[];
          this.allEventsCache = this.events;       // cash for desc
          this.performances = [];
        } else {
          this.performances = (res ?? []) as PerformanceResultDto[];
          this.events = [];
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
  }

  toggleAdvanced() {
    this.showAdvancedFilters = !this.showAdvancedFilters;
  }

  submit() {
    this.triggerSearch();
  }

  clear() {
    this.form.reset({ query: '' });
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
}
