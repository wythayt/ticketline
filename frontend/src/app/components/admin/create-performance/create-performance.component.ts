import { Component, OnInit, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  AbstractControl,
  FormControl,
  FormArray,
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatAutocompleteModule, MatAutocompleteTrigger } from '@angular/material/autocomplete';
import { MatInputModule } from '@angular/material/input';
import { Router } from '@angular/router';

import { CreatePerformanceService } from '../../../services/admin/create-performance.service';
import {
  CreatePerformanceRequest,
  VenueType
} from '../../../dtos/admin/create-performance-request';
import { NotificationService } from '../../../core/notification.service';
import { EventDto } from '../../../dtos/event';

@Component({
  selector: 'app-create-performance',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatButtonModule,
    MatAutocompleteModule,
    MatInputModule
  ],
  templateUrl: './create-performance.component.html',
  styleUrls: ['./create-performance.component.scss']
})
export class CreatePerformanceComponent implements OnInit {

  form!: FormGroup;

  events: string[] = [];
  private eventOptions: EventDto[] = [];
  @ViewChild(MatAutocompleteTrigger) eventAutoTrigger?: MatAutocompleteTrigger;

  loading = false;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  readonly venueTypes: VenueType[] = ['STANDING', 'SEATED', 'SECTOR'];

  readonly sectorNames: string[] = [
    'A', 'B', 'C', 'D', 'E', 'F',
    'G', 'H', 'I', 'J', 'K', 'L'
  ];

  /** Used as [min] for date input */
  todayIso = '';

  /** Local term for event title filtering */
  private eventSearch = '';
  private selectedEventTitle: string | null = null;

  constructor(
    private fb: FormBuilder,
    private performanceService: CreatePerformanceService,
    private notify: NotificationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.todayIso = new Date().toISOString().split('T')[0];
    this.initForm();
    this.loadEvents();

    // Update validators when venue type changes
    this.form.get('venueType')!.valueChanges.subscribe(type => {
      this.updateVenueValidators(type as VenueType);
    });
    this.updateVenueValidators(this.currentVenueType);

    const eventSearchControl = this.form.get('eventSearch') as FormControl;
    eventSearchControl.valueChanges.subscribe(value => {
      if (typeof value === 'string') {
        const trimmed = value.trim();
        this.eventSearch = value;

        const localMatch = this.findEventIdByTitle(trimmed);
        if (localMatch != null) {
          this.selectedEventTitle = trimmed;
          this.form.get('eventId')!.setValue(localMatch);
          return;
        }

        if (this.selectedEventTitle && trimmed === this.selectedEventTitle) {
          return;
        }
        this.selectedEventTitle = null;
        this.form.get('eventId')!.setValue(null);
        return;
      }
      this.eventSearch = '';
      this.selectedEventTitle = null;
      this.form.get('eventId')!.setValue(null);
    });
  }

  private initForm(): void {
    this.form = this.fb.group({
      eventId: [null, [Validators.required]],
      eventSearch: [''],
      date: ['', [Validators.required, this.fourDigitYearValidator, this.notInPastValidator]],
      time: ['', [Validators.required]],
      city: ['', [Validators.required, Validators.maxLength(150)]],
      venue: ['', [Validators.required, Validators.maxLength(150)]],
      venueType: ['STANDING', [Validators.required]],

      // Standing (validators are added dynamically)
      standingCapacity: [null],
      standingPrice: [null],

      // Seated layout – 5 price categories (validators are added dynamically)
      seatedPrices: this.fb.array(
        Array.from({ length: 5 }, () =>
          this.fb.control(null)
        )
      ),

      // Sector layout – 12 sectors (validators are added dynamically)
      sectorCapacities: this.fb.array(
        Array.from({ length: 12 }, () =>
          this.fb.control(null)
        )
      ),
      sectorPrices: this.fb.array(
        Array.from({ length: 12 }, () =>
          this.fb.control(null)
        )
      )
    });
  }

  private loadEvents(): void {
    this.performanceService.getEvents().subscribe({
      next: events => {
        this.eventOptions = events ?? [];
        this.events = Array.from(
          new Set(
            this.eventOptions
              .map(event => (event.title ?? '').trim())
              .filter(Boolean)
          )
        ).sort((a, b) => a.localeCompare(b));
      },
      error: err => {
        console.error(err);
        this.errorMessage = 'Failed to load events.';
      }
    });
  }

  // ---- Form getters --------------------------------------------------------

  get fc() {
    return this.form.controls;
  }

  get seatedPricesArray(): FormArray {
    return this.form.get('seatedPrices') as FormArray;
  }

  get sectorCapacitiesArray(): FormArray {
    return this.form.get('sectorCapacities') as FormArray;
  }

  get sectorPricesArray(): FormArray {
    return this.form.get('sectorPrices') as FormArray;
  }

  get currentVenueType(): VenueType {
    return this.form.value.venueType as VenueType;
  }

  get filteredEvents(): string[] {
    const term = this.eventSearch.trim().toLowerCase();
    if (!term) {
      return this.events;
    }
    return this.events.filter(e =>
      e.toLowerCase().includes(term)
    );
  }

  // Helpers for sector controls in template
  getSectorCapacityControl(index: number): AbstractControl {
    return this.sectorCapacitiesArray.at(index);
  }

  getSectorPriceControl(index: number): AbstractControl {
    return this.sectorPricesArray.at(index);
  }

  onEventSelected(title: string): void {
    this.selectedEventTitle = title.trim();
    this.eventSearch = title;
    (this.form.get('eventSearch') as FormControl)
      .setValue(title, { emitEvent: false });

    const localMatch = this.findEventIdByTitle(title);
    if (localMatch != null) {
      this.form.get('eventId')!.setValue(localMatch);
      this.form.get('eventId')!.markAsDirty();
      this.form.get('eventId')!.markAsTouched();
      return;
    }

    this.performanceService.getEventIdByTitle(title).subscribe({
      next: eventId => {
        this.form.get('eventId')!.setValue(eventId);
        this.form.get('eventId')!.markAsDirty();
        this.form.get('eventId')!.markAsTouched();
      },
      error: err => {
        console.error(err);
        this.selectedEventTitle = null;
        this.form.get('eventId')!.setValue(null);
      }
    });
  }

  clearEventIfInvalid(): void {
    const eventId = this.form.get('eventId')!.value;
    if (!eventId) {
      this.form.get('eventSearch')!.setValue('');
      this.eventSearch = '';
      this.selectedEventTitle = null;
    }
  }

  deferClearEventIfInvalid(): void {
    setTimeout(() => {
      if (this.eventAutoTrigger?.panelOpen) {
        return;
      }
      this.clearEventIfInvalid();
    }, 0);
  }

  // ---- Validators ----------------------------------------------------------

  /** Disallow dates in the past (compared to today). */
  private readonly notInPastValidator =
    (control: AbstractControl): ValidationErrors | null => {
      const raw = control.value;
      if (!raw) {
        return null;
      }

      const selected = new Date(raw);
      const today = new Date();

      selected.setHours(0, 0, 0, 0);
      today.setHours(0, 0, 0, 0);

      return selected < today ? { pastDate: true } : null;
    };

  /** Enforce 4-digit year for date input. */
  private readonly fourDigitYearValidator =
    (control: AbstractControl): ValidationErrors | null => {
      const raw = (control.value || '').toString().trim();
      if (!raw) {
        return null;
      }
      const isoMatch = raw.match(/^(\d{4})-(\d{2})-(\d{2})$/);
      if (isoMatch) {
        return null;
      }
      const euMatch = raw.match(/^(\d{2})\/(\d{2})\/(\d{4})$/);
      if (euMatch) {
        return null;
      }
      const hasLongYear = raw.match(/\d{5,}/);
      return hasLongYear ? { yearLength: true } : null;
    };

  /**
   * Apply validators depending on selected venue type.
   * Prices are required and must be > 0.
   * Capacities are required and must be >= 1.
   */
  private updateVenueValidators(type: VenueType): void {
    const standingCapacity = this.form.get('standingCapacity')!;
    const standingPrice = this.form.get('standingPrice')!;

    // Reset all validators first
    standingCapacity.clearValidators();
    standingPrice.clearValidators();
    this.seatedPricesArray.controls.forEach(c => c.clearValidators());
    this.sectorCapacitiesArray.controls.forEach(c => c.clearValidators());
    this.sectorPricesArray.controls.forEach(c => c.clearValidators());

    if (type === 'STANDING') {
      standingCapacity.setValidators([Validators.required, Validators.min(1)]);
      standingPrice.setValidators([Validators.required, Validators.min(0.01)]);
    }

    if (type === 'SEATED') {
      this.seatedPricesArray.controls.forEach(c => {
        c.setValidators([Validators.required, Validators.min(0.01)]);
      });
    }

    if (type === 'SECTOR') {
      this.sectorCapacitiesArray.controls.forEach(c => {
        c.setValidators([Validators.required, Validators.min(1)]);
      });
      this.sectorPricesArray.controls.forEach(c => {
        c.setValidators([Validators.required, Validators.min(0.01)]);
      });
    }

    standingCapacity.updateValueAndValidity();
    standingPrice.updateValueAndValidity();
    this.seatedPricesArray.controls.forEach(c => c.updateValueAndValidity());
    this.sectorCapacitiesArray.controls.forEach(c => c.updateValueAndValidity());
    this.sectorPricesArray.controls.forEach(c => c.updateValueAndValidity());
  }

  // ---- Submit --------------------------------------------------------------

  submit(): void {
    this.errorMessage = null;
    this.successMessage = null;

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.errorMessage = 'Please fix all validation errors before submitting.';
      return;
    }

    const v = this.form.value;
    const normalizedDate = this.normalizeDateForPayload(v.date);
    const normalizedTime = this.normalizeTimeForPayload(v.time);
    if (!normalizedDate) {
      this.errorMessage = 'Invalid date format. Please use a valid date.';
      return;
    }
    if (!normalizedTime) {
      this.errorMessage = 'Invalid time format. Please use a valid time.';
      return;
    }

    // Explicitly convert numbers so DTO really contains numbers, not strings
    const payload: CreatePerformanceRequest = {
      eventId: Number(v.eventId),
      date: normalizedDate,
      time: normalizedTime,
      city: v.city.trim(),
      venue: v.venue.trim(),
      venueType: v.venueType as VenueType,

      standingCapacity: v.standingCapacity != null ? Number(v.standingCapacity) : undefined,
      standingPrice: v.standingPrice != null ? Number(v.standingPrice) : undefined,
      seatedPrices: this.seatedPricesArray.value.map((p: any) => Number(p)),
      sectorCapacities: this.sectorCapacitiesArray.value.map((c: any) => Number(c)),
      sectorPrices: this.sectorPricesArray.value.map((p: any) => Number(p))
    };

    this.loading = true;

    this.performanceService.createPerformanceWithVenue(payload).subscribe({
        next: performanceId => {
        this.successMessage = `Performance created successfully (id: ${performanceId}).`;
        this.loading = false;
        this.notify.success('Performance created successfully.');
        this.resetForm();
        this.router.navigate(['/admin/resolve-issue']);
      },
      error: err => {
        console.error(err);
        this.errorMessage = err?.error || 'Failed to create performance.';
        this.loading = false;
      }
    });
  }

  private resetForm(): void {
    const eventsCache = this.events;
    this.initForm();
    this.events = eventsCache;
    this.updateVenueValidators(this.currentVenueType);
  }

  private normalizeDateForPayload(raw: string): string | null {
    if (!raw) {
      return null;
    }
    const trimmed = String(raw).trim();
    if (/^\d{4}-\d{2}-\d{2}$/.test(trimmed)) {
      return trimmed;
    }
    const match = trimmed.match(/^(\d{2})\/(\d{2})\/(\d{4})$/);
    if (match) {
      const [, d, m, y] = match;
      return `${y}-${m}-${d}`;
    }
    return null;
  }

  private normalizeTimeForPayload(raw: string): string | null {
    if (!raw) {
      return null;
    }
    const trimmed = String(raw).trim();
    const h24 = trimmed.match(/^(\d{1,2}):(\d{2})$/);
    if (h24) {
      const h = Number(h24[1]);
      const m = Number(h24[2]);
      if (h >= 0 && h <= 23 && m >= 0 && m <= 59) {
        return `${h.toString().padStart(2, '0')}:${h24[2]}`;
      }
      return null;
    }
    const h12 = trimmed.match(/^(\d{1,2}):(\d{2})\s*([AaPp][Mm])$/);
    if (h12) {
      let h = Number(h12[1]);
      const m = h12[2];
      const mer = h12[3].toUpperCase();
      if (h < 1 || h > 12) {
        return null;
      }
      if (mer === 'PM' && h !== 12) {
        h += 12;
      }
      if (mer === 'AM' && h === 12) {
        h = 0;
      }
      return `${h.toString().padStart(2, '0')}:${m}`;
    }
    return null;
  }

  private findEventIdByTitle(title: string): number | null {
    const normalized = title.trim().toLowerCase();
    if (!normalized) {
      return null;
    }

    const exactMatch = this.eventOptions.find(
      event => (event.title ?? '').trim().toLowerCase() === normalized
    );

    return exactMatch?.id ?? null;
  }
}
