import {Component, OnDestroy, OnInit} from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  FormGroup, ReactiveFormsModule,
  ValidationErrors,
  Validators
} from '@angular/forms';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';
import {UserAuthService} from '../../../../services/user-auth/user-auth.service';
import {NotificationService} from '../../../../core/notification.service';
import {passwordValidator} from '../../validators/password.validator';
import {NgIf} from '@angular/common';

@Component({
  selector: 'app-reset-password-page',
  templateUrl: './reset-password-page.component.html',
  imports: [
    ReactiveFormsModule,
    NgIf,
    RouterLink
  ],
  styleUrls: ['./reset-password-page.component.scss']
})
export class ResetPasswordPageComponent implements OnInit, OnDestroy {

  form!: FormGroup;
  token: string | null = null;

  isSubmitting = false;
  isExpired = false;
  tokenInvalid = false;

  errorMessage: string | null = null;
  successMessage: string | null = null;

  private expiryTotalSeconds = 1 * 15;
  expiryRemainingSeconds = this.expiryTotalSeconds;
  private timerId: number | null = null;
  showNewPassword = false;
  showConfirmPassword = false;


  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private auth: UserAuthService,
    private notify: NotificationService
  ) {
  }

  ngOnInit(): void {
    this.token = this.route.snapshot.queryParamMap.get('token');

    this.form = this.fb.group(
      {
        newPassword: ['', [Validators.required, passwordValidator]],
        confirmPassword: ['', [Validators.required]]
      },
      {validators: ResetPasswordPageComponent.passwordsMatchValidator}
    );

    if (!this.token) {
      this.markTokenInvalid('This reset link is invalid. Please request a new one.');
      return;
    }

    this.auth.getResetTokenRemaining(this.token).subscribe({
      next: (res) => {
        const remaining = res?.remainingSeconds ?? 0;
        if (remaining <= 0) {
          this.markAsExpired();
          return;
        }
        this.startExpiryCountdown(remaining);
      },
      error: (err) => {
        const status = err?.status;
        const backendMessage = err?.error?.message as string | undefined;

        if (status === 400 || status === 409) {
          this.markTokenInvalid(
            backendMessage || 'This reset link is invalid or has expired. Please request a new one.'
          );
          return;
        }

        this.startExpiryCountdown(this.expiryTotalSeconds);
      }
    });
  }

  ngOnDestroy(): void {
    if (this.timerId !== null) {
      window.clearInterval(this.timerId);
      this.timerId = null;
    }
  }

  get pf(): { [key: string]: AbstractControl } {
    return this.form.controls;
  }

  get expiryLabel(): string {
    const m = Math.floor(this.expiryRemainingSeconds / 60);
    const s = this.expiryRemainingSeconds % 60;
    return `${m}:${s.toString().padStart(2, '0')}`;
  }

  private startExpiryCountdown(initialSeconds: number): void {
    this.expiryRemainingSeconds = initialSeconds;
    this.isExpired = false;

    if (this.timerId !== null) {
      window.clearInterval(this.timerId);
    }

    this.timerId = window.setInterval(() => {
      this.expiryRemainingSeconds--;

      if (this.expiryRemainingSeconds <= 0) {
        this.markAsExpired();
      }
    }, 1000);
  }

  private markTokenInvalid(message?: string): void {
    this.tokenInvalid = true;
    this.isExpired = true;
    this.errorMessage = message ?? 'Your reset link is invalid or has expired. Please request a new one.';
    this.form.disable();

    if (this.timerId !== null) {
      window.clearInterval(this.timerId);
      this.timerId = null;
    }
  }

  private markAsExpired(): void {
    this.markTokenInvalid('This reset link has expired. Please request a new one.');
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    if (!this.token || this.isExpired) {
      this.markTokenInvalid('This reset link is invalid or has expired. Please request a new one.');
      return;
    }

    this.isSubmitting = true;
    this.errorMessage = null;
    this.successMessage = null;

    const newPassword = this.form.value.newPassword;
    const confirmPassword = this.form.value.confirmPassword;

    this.auth.resetPassword({
      token: this.token,
      newPassword,
      confirmPassword
    }).subscribe({
      next: (res) => {
        this.isSubmitting = false;
        this.successMessage = res.message ?? 'Your password has been updated. You can now sign in.';
        this.notify.success(this.successMessage!);
        this.router.navigate(['/login']);
      },
      error: (err) => {
        this.isSubmitting = false;

        const status = err?.status;
        const backendMessage = err?.error?.message as string | undefined;

        if (status === 400 || status === 409) {
          this.markTokenInvalid(
            backendMessage || 'This reset link is invalid or has expired. Please request a new one.'
          );
          return;
        }

        if (status === 422) {
          this.errorMessage = backendMessage || 'Your new password does not meet the security requirements.';
          this.notify.error(this.errorMessage);
          return;
        }

        this.errorMessage = backendMessage || 'Something went wrong while resetting your password.';
        this.notify.error(this.errorMessage);
      }
    });
  }

  onRequestNewLink(): void {
    this.router.navigate(['/forgot-password']);
  }

  private static passwordsMatchValidator(group: AbstractControl): ValidationErrors | null {
    const newPassword = group.get('newPassword')?.value;
    const confirm = group.get('confirmPassword')?.value;

    if (!newPassword || !confirm) {
      return null;
    }

    return newPassword === confirm ? null : {passwordMismatch: true};
  }
}
