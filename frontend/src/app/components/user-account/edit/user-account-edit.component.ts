import {Component, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {FormBuilder, FormGroup, Validators, AbstractControl, ReactiveFormsModule} from '@angular/forms';
import {RouterLink} from '@angular/router';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatButtonModule} from '@angular/material/button';
import {UserAccountService} from '../../../services/user-account/user-account.service';
import {NotificationService} from '../../../core/notification.service';
import {ProfileDto} from "../../../dtos/user-account/account-overview.dto";
import {emailValidator} from "../../user-auth/validators/email.validator";
import {nameValidator} from "../../user-auth/validators/name.validator";
import {passwordValidator} from "../../user-auth/validators/password.validator";
import {NgIf} from "@angular/common";

@Component({
  selector: 'app-user-account-edit',
  templateUrl: './user-account-edit.component.html',
  styleUrls: ['./user-account-edit.component.scss'],
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, MatFormFieldModule, MatInputModule, MatButtonModule, NgIf],
})
export class UserAccountEditComponent implements OnChanges, OnInit {
  @Input() profile: ProfileDto | null = null;
  private originalProfile?: ProfileDto;

  profileForm: FormGroup;
  passwordForm: FormGroup;

  savingDetails = false;
  changingPassword = false;
  showCurrentPassword = false;
  showNewPassword = false;
  showConfirmNewPassword = false;

  constructor(
    private fb: FormBuilder,
    private account: UserAccountService,
    private notify: NotificationService
  ) {
    this.profileForm = this.fb.group({
      firstName: ['', [Validators.required, nameValidator]],
      lastName: ['', [Validators.required, nameValidator]],
      email: ['', [Validators.required, emailValidator]],
    });

    this.passwordForm = this.fb.group(
      {
        currentPassword: ['', [Validators.required, passwordValidator]],
        newPassword: ['', [Validators.required, passwordValidator]],
        confirmNewPassword: ['', [Validators.required, passwordValidator]],
      },
      {
        validators: [
          this.matchPair('newPassword', 'confirmNewPassword', 'newMismatch'),
        ],
      }
    );
  }

  get fc() {
    return this.profileForm.controls;
  }

  get pf() {
    return this.passwordForm.controls;
  }

  get passwordFormInvalid(): boolean {
    return (
      this.passwordForm.invalid &&
      (this.pf.currentPassword.touched ||
        this.pf.newPassword.touched ||
        this.pf.confirmNewPassword.touched)
    );
  }

  get detailsDisabled(): boolean {
    return this.profileForm.invalid || this.profileForm.pristine || this.savingDetails;
  }

  get passwordDisabled(): boolean {
    return this.passwordForm.invalid || this.passwordForm.pristine || this.changingPassword;
  }

  ngOnChanges(ch: SimpleChanges): void {
    if (ch['profile']?.currentValue) {
      this.originalProfile = ch['profile'].currentValue as ProfileDto;
      this.profileForm.patchValue({
        firstName: this.profile?.firstName ?? '',
        lastName: this.profile?.lastName ?? '',
        email: this.profile?.email ?? '',
      });
      this.profileForm.markAsPristine();
    }
  }


  private matchPair(a: string, b: string, errorKey: string) {
    return (group: AbstractControl) => {
      const av = group.get(a)?.value ?? '';
      const bv = group.get(b)?.value ?? '';
      return av && bv && av !== bv ? {[errorKey]: true} : null;
    };
  }

  onCancel(): void {
    history.back();
  }

  onSaveDetails(): void {
    if (this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }
    this.savingDetails = true;

    const req = {
      firstName: this.fc.firstName.value,
      lastName: this.fc.lastName.value,
      email: this.fc.email.value,
    };

    this.account.updateProfile(req).subscribe({
      next: updated => {
        this.notify.success('Profile updated.');
        this.profileForm.markAsPristine();
        this.profile = updated;
        this.savingDetails = false;
      },
      error: err => {
        this.savingDetails = false;
      },
    });
  }

  onChangePassword(): void {
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }
    this.changingPassword = true;

    const req = {
      currentPassword: this.pf.currentPassword.value,
      newPassword: this.pf.newPassword.value,
    };

    this.account.changePassword(req).subscribe({
      next: () => {
        this.notify.success('Password changed.');
        this.resetPasswordForm();
        this.changingPassword = false;
      },
      error: err => {
        this.changingPassword = false;
      },
    });
  }

  onResetPasswordForm(): void {
    this.resetPasswordForm();
  }

  private resetPasswordForm(): void {
    this.passwordForm.reset();
    this.showCurrentPassword = false;
    this.showNewPassword = false;
    this.showConfirmNewPassword = false;
  }

  ngOnInit(): void {
    if (!this.profile) {
      this.account.getAccountOverview().subscribe({
        next: (ov) => {
          this.profile = ov.profile;
          this.originalProfile = ov.profile;
          this.profileForm.reset({
            firstName: ov.profile.firstName ?? '',
            lastName: ov.profile.lastName ?? '',
            email: ov.profile.email ?? '',
          });
          this.profileForm.markAsPristine();
        }
      });
    }
  }

}
