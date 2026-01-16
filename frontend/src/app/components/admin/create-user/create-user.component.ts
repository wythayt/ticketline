import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { NotificationService } from '../../../core/notification.service';
import { emailValidator } from '../../user-auth/validators/email.validator';
import { nameValidator } from '../../user-auth/validators/name.validator';
import { AdminCreateUserService } from '../../../services/admin/create-user.service';
import { normalizeHttpError } from '../../user-auth';
import { CreateUserRequestDto } from '../../../dtos/admin/create-user';
import { ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-create-user',
  templateUrl: './create-user.component.html',
  styleUrls: ['./create-user.component.scss'],
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule, MatButtonModule]
})
export class CreateUserComponent {
  form: FormGroup = this.fb.group({
    firstName: ['', [Validators.required, nameValidator]],
    lastName: ['', [Validators.required, nameValidator]],
    email: ['', [Validators.required, emailValidator]],
    role: ['', [Validators.required]]
  });

  submitted = false;
  loading = false;

  // for dropdown
  roles = [
    { value: 'CUSTOMER', label: 'Customer' },
    { value: 'ADMIN', label: 'Admin' }
  ] as const;

  constructor(
    private fb: FormBuilder,
    private api: AdminCreateUserService,
    private notify: NotificationService,
  ) {}

  submit(): void {
    this.submitted = true;
    if (this.form.invalid || this.loading) return;

    this.loading = true;

    const { firstName, lastName, email, role } = this.form.getRawValue();

    const req: CreateUserRequestDto = {
      firstName,
      lastName,
      email,
      role
    };

    this.api.create(req).subscribe({
      next: (res) => {
        this.loading = false;
        this.notify.success('User created. Password reset email sent.');
        this.form.reset();
        this.submitted = false;

      },
      error: (rawErr) => {
        this.loading = false;

        const err = normalizeHttpError(rawErr);

        if (err?.status === 409) {
          this.notify.error('This email already exists.');
        } else if (err?.status === 422) {
          this.notify.error('Please check the form and try again.');
        } else {
          this.notify.error(err.message ?? 'Could not create user. Try again later.');
        }
      }
    });
  }

  get fc() {
    return this.form.controls;
  }
}
