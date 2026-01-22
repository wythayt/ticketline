import { Component } from '@angular/core';
import { AbstractControl, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AdminCreateNewsService } from '../../../services/admin/create-news.service';
import { CreateNewsRequest } from '../../../dtos/admin/create-news-request';
import { NotificationService } from '../../../core/notification.service';
import { normalizeHttpError } from '../../user-auth';
import { ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';


@Component({
  selector: 'app-create-news',
  templateUrl: './create-news.component.html',
  styleUrls: ['./create-news.component.scss'],
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule, MatButtonModule]
})
export class CreateNewsComponent {
  form: FormGroup;
  loading = false;
  submitted = false;
  image: File | null = null;
  previewUrl: string | null = null;
  fileName: string | null = null;

  constructor(
    private fb: FormBuilder,
    private createNewsService: AdminCreateNewsService,
    private notify: NotificationService
  ) {
    this.form = this.fb.group({
      title: ['', [Validators.required, Validators.maxLength(120)]],
      summary: ['', [Validators.required, Validators.maxLength(400)]],
      fullText: ['', [Validators.required]],
      image: [null, [Validators.required]],
    });
  }

  get fc(): { [key: string]: AbstractControl } {
    return this.form.controls;
  }


  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;

    if (!file) {
      return;
    }

    this.image = file;
    this.fileName = file.name;

    const reader = new FileReader();
    reader.onload = () => {
      this.previewUrl = reader.result as string;
    };
    reader.readAsDataURL(file);

    this.form.patchValue({ image: file });
    this.form.get('image')?.updateValueAndValidity();
  }

  submit(): void {
    this.submitted = true;

    if (this.form.invalid || !this.image) {
      return;
    }

    const req: CreateNewsRequest = {
      title: String(this.form.value.title).trim(),
      summary: String(this.form.value.summary).trim(),
      fullText: String(this.form.value.fullText).trim(),
    };

    this.loading = true;

    this.createNewsService.create(req, this.image).subscribe({
      next: () => {
        this.loading = false;
        this.notify.success('News created successfully.');
        this.resetForm();
      },
      error: (rawErr) => {
        const err = normalizeHttpError(rawErr);

        this.loading = false;
        this.notify.error(err.message ??'Failed to create news. Please try again.');
      },
    });
  }

  resetForm(): void {
    this.form.reset();
    this.image = null;
    this.submitted = false;
    this.previewUrl = null;
    this.fileName = null;
  }
}
