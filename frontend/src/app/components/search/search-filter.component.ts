import { Component, OnInit, DestroyRef, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { SearchService, SearchMode, EventDto } from '../../services/search.service';
import { RouterModule } from '@angular/router';
import { HighlightPipe } from '../../pipes/highlight.pipe';
import {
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

@Component({
  selector: 'app-search-filter',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule, HighlightPipe],
  templateUrl: './search-filter.component.html',
  styleUrls: ['./search-filter.component.scss'],
})
export class SearchFilterComponent implements OnInit {
  private destroyRef = inject(DestroyRef);
  mode: SearchMode = 'EVENTS';
  showAdvancedFilters = false;

  // events grid/list below
  events: EventDto[] = [];
  loading = false;
  error: string | null = null;

  form = new FormGroup({
    query: new FormControl<string>('', { nonNullable: true }),
  });

  // quickFilters пока оставим, но позже привяжем к category
  quickFilters = [
    { label: 'CONCERTS', value: 'CONCERTS' },
    { label: 'THEATRE', value: 'THEATRE' },
    { label: 'COMEDY', value: 'COMEDY' },
    { label: 'FAMILY', value: 'FAMILY' },
  ];

  constructor(private searchService: SearchService) {}

  ngOnInit(): void {
    // life search
    this.form.controls.query.valueChanges
      .pipe(
        startWith(this.form.controls.query.value),
        map((v) => (v ?? '').trim()),
        debounceTime(300),
        distinctUntilChanged(),
        tap(() => {
          this.loading = true;
          this.error = null;
        }),
        switchMap((q) => {
          // пока реально работает только EVENTS
          if (this.mode !== 'EVENTS') {
            this.loading = false;
            return of([] as EventDto[]);
          }

          // empty query => all events are shown
          return this.searchService.searchEvents({ query: q }).pipe(
            catchError((e) => {
              console.error(e);
              this.error = 'Search failed';
              return of([] as EventDto[]);
            })
          );
        }),
        tap(() => (this.loading = false)),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe((res) => {
        this.events = res ?? [];
      });
  }

  setMode(m: SearchMode) {
    this.mode = m;
    // when switching tabs, you can leave the current query, but restart the search
    this.triggerSearch();
  }

  toggleAdvanced() {
    this.showAdvancedFilters = !this.showAdvancedFilters;
  }

  applyQuickFilter(value: string) {
    this.form.patchValue({ query: value });
  }

  // Enter calls ngSubmit (as search icon)
  submit() {
    this.triggerSearch();
  }

  clear() {
    this.form.reset({ query: '' });
  }

  runSearch() {
    const q = (this.form.value.query ?? '').trim();

    this.loading = true;
    this.error = null;

    // Пока реализуем реально только EVENTS -> возвращаем EventDto[]
    // Остальные табы подключим на следующем шаге, когда будут UI поля под них.
    if (this.mode === 'EVENTS') {
      // Пустой q => хотим "все events".
      // Самый удобный контракт: backend трактует пустой query как "все".
      this.searchService.searchEvents({ query: q }).subscribe({
        next: (res) => {
          this.events = res ?? [];
          this.loading = false;
        },
        error: (e) => {
          this.loading = false;
          this.error = 'Search failed';
          console.error(e);
        }
      });
      return;
    }

    // временно для остальных табов — не ломаем UI
    this.loading = false;
  }

  searchByOrganization(name?: string) {
    if (!name) return;
    this.form.patchValue({ query: name });
    this.runSearch();
  }

  private triggerSearch() {
    const q = this.form.controls.query.value.trim();
    this.form.controls.query.setValue(q);
  }

  protected readonly String = String;
}
