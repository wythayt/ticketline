import { Component, OnInit } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { SearchService, SearchMode, EventDto } from '../../services/search.service';
import {RouterModule} from "@angular/router";

@Component({
  selector: 'app-search-filter',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './search-filter.component.html',
  styleUrls: ['./search-filter.component.scss'],
})
export class SearchFilterComponent implements OnInit {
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
    //default: all events are shown
    this.runSearch();
  }

  setMode(m: SearchMode) {
    this.mode = m;
    // when switching tabs, you can leave the current query, but restart the search
    this.runSearch();
  }

  toggleAdvanced() {
    this.showAdvancedFilters = !this.showAdvancedFilters;
  }

  applyQuickFilter(value: string) {
    this.form.patchValue({ query: value });
    this.runSearch();
  }

  // Enter calls ngSubmit (as search icon)
  submit() {
    this.runSearch();
  }

  clear() {
    this.form.reset({ query: '' });
    this.runSearch();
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
}
