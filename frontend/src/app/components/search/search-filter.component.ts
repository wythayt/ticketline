import { Component } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

type SearchMode = 'EVENTS' | 'ARTISTS' | 'LOCATION' | 'TIME';

@Component({
  selector: 'app-search-filter',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './search-filter.component.html',
  styleUrls: ['./search-filter.component.scss'],
})
export class SearchFilterComponent {
  mode: SearchMode = 'EVENTS';
  showAdvancedFilters = false;

  form = new FormGroup({
    query: new FormControl<string>('', { nonNullable: true }),
  });

  //fast filters
  quickFilters = [
    { label: 'CONCERTS', value: 'CONCERTS' },
    { label: 'THEATRE', value: 'THEATRE' },
    { label: 'COMEDY', value: 'COMEDY' },
    { label: 'FAMILY', value: 'FAMILY' },
  ];

  setMode(m: SearchMode) {
    this.mode = m;
  }

  toggleAdvanced() {
    this.showAdvancedFilters = !this.showAdvancedFilters;
  }

  applyQuickFilter(value: string) {
    // пока просто подставим в строку — дальше заменим на реальные criteria
    this.form.patchValue({ query: value });
  }

  submit() {
    const q = this.form.value.query ?? '';
    // TODO: в следующем шаге — дергать SearchService + отображать результаты
    console.log('search submit:', { mode: this.mode, query: q });
  }

  clear() {
    this.form.reset({ query: '' });
  }
}
