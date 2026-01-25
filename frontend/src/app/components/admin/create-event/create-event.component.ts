import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  FormGroup,
  Validators,
  ReactiveFormsModule
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { Router } from '@angular/router';

import { CreateEventService } from '../../../services/admin/create-event.service';
import { CreateEventRequest } from '../../../dtos/admin/create-event-request';
import { NotificationService } from '../../../core/notification.service';

@Component({
  selector: 'app-create-event',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatButtonModule
  ],
  templateUrl: './create-event.component.html',
  styleUrls: ['./create-event.component.scss']
})
export class CreateEventComponent implements OnInit {

  /** Reactive form with all event fields (except image file). */
  form!: FormGroup;

  /** UI state flags. */
  loading = false;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  /** Selected image file and its preview. */
  selectedFile: File | null = null;
  selectedFileName: string | null = null;
  imagePreview: string | null = null;

  /** Categories must match backend EventCategory enum. */
  readonly categories: string[] = [
    'CONCERT',
    'THEATER',
    'SPORTS',
    'COMEDY',
    'FESTIVAL',
    'EXHIBITION',
    'OTHER'
  ];

  constructor(
    private fb: FormBuilder,
    private createEventService: CreateEventService,
    private notify: NotificationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    // Initialize reactive form with validators that mirror backend rules.
    this.form = this.fb.group({
      title: [
        '',
        [
          Validators.required,
          Validators.maxLength(150)
        ]
      ],
      category: [
        '',
        [
          Validators.required
        ]
      ],
      organization: [
        '',
        [
          Validators.required,
          Validators.maxLength(100)
        ]
      ],
      duration: [
        null,
        [
          Validators.required,
          Validators.min(1),
          // Positive integer only (no decimals).
          Validators.pattern(/^[1-9]\d*$/)
        ]
      ],
      description: [
        '',
        [
          Validators.maxLength(300) // Optional, but limited to 300 chars
        ]
      ]
    });
  }

  /**
   * Convenience getter to access controls in the template:
   * fc.title, fc.category, etc.
   */
  get fc() {
    return this.form.controls;
  }

  /**
   * Handles image file selection.
   * Stores the file, its name and generates a local preview.
   */
  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;

    if (!input.files || input.files.length === 0) {
      this.selectedFile = null;
      this.selectedFileName = null;
      this.imagePreview = null;
      return;
    }

    const file = input.files[0];
    const maxSizeBytes = 5 * 1024 * 1024;
    const allowedTypes = ['image/jpeg', 'image/png'];

    if (!allowedTypes.includes(file.type)) {
      this.notify.error('Unsupported image format. Use JPG or PNG.');
      this.clearImage(input);
      return;
    }

    if (file.size > maxSizeBytes) {
      this.notify.error('Image is too large. Maximum size is 5 MB.');
      this.clearImage(input);
      return;
    }

    this.selectedFile = file;
    this.selectedFileName = file.name;

    const reader = new FileReader();
    reader.onload = () => {
      this.imagePreview = reader.result as string;
    };
    reader.readAsDataURL(file);
  }

  /**
   * Clears selected image state and resets the file input element.
   */
  clearImage(fileInput: HTMLInputElement): void {
    this.selectedFile = null;
    this.selectedFileName = null;
    this.imagePreview = null;
    fileInput.value = '';
  }

  /**
   * Submits the form to the backend if all validations pass.
   */
  submit(): void {
    this.errorMessage = null;
    this.successMessage = null;

    // Trigger validation messages.
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.errorMessage = 'Please fix all validation errors before submitting.';
      return;
    }

    // Image is required from the UI perspective.
    if (!this.selectedFile) {
      this.errorMessage = 'Image is required.';
      return;
    }

    const v = this.form.value;

    // Build DTO that matches backend EventCreationDto.
    const request: CreateEventRequest = {
      title: v.title.trim(),
      description: v.description?.trim() || null,
      category: v.category,
      duration: Number(v.duration),
      OrganizationName: v.organization.trim()
    };

    this.loading = true;

    this.createEventService.createEvent(request, this.selectedFile)
      .subscribe({
        next: (id: number) => {
          this.successMessage = `Event created successfully (id: ${id}).`;
          this.loading = false;
          this.notify.success('Event created successfully.');
          this.resetForm();
          this.router.navigate(['/admin/resolve-issue']);
        },
        error: (err) => {
          console.error(err);
          this.errorMessage = err?.error || 'Failed to create event.';
          this.loading = false;
        }
      });
  }

  /**
   * Resets the form and image state after a successful submission.
   */
  private resetForm(): void {
    this.form.reset();
    this.selectedFile = null;
    this.selectedFileName = null;
    this.imagePreview = null;
  }
}
