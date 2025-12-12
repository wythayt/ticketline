import {Component, Input, OnChanges, SimpleChanges} from '@angular/core';
import {FormBuilder, FormGroup, Validators, AbstractControl, ReactiveFormsModule} from '@angular/forms';
import {RouterLink} from '@angular/router';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatButtonModule} from '@angular/material/button';
import {ProfileDto} from '../../../dtos/user-account/profile.dto';

@Component({
  selector: 'app-user-account-edit',
  templateUrl: './user-account-edit.component.html',
  styleUrls: ['./user-account-edit.component.scss'],
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, MatFormFieldModule, MatInputModule, MatButtonModule]
})
export class UserAccountEditComponent implements OnChanges {
  @Input() profile: ProfileDto | null = null;

  profileForm: FormGroup;
  passwordForm: FormGroup;

  constructor(private fb: FormBuilder) {
    this.profileForm = this.fb.group({
      firstName: [''],
      lastName: [''],
      email: ['', [Validators.email]],
      phone: ['']
    });

    this.passwordForm = this.fb.group(
      {
        currentPassword: ['', Validators.required],
        confirmCurrentPassword: ['', Validators.required],
        newPassword: ['', [Validators.minLength(8)]],
        confirmNewPassword: ['']
      },
      {
        validators: [this.matchPair('currentPassword', 'confirmCurrentPassword', 'currentMismatch'),
          this.matchPair('newPassword', 'confirmNewPassword', 'newMismatch')]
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
    return this.passwordForm.invalid &&
      (this.pf.currentPassword.touched || this.pf.confirmCurrentPassword.touched ||
        this.pf.newPassword.touched || this.pf.confirmNewPassword.touched);
  }

  ngOnChanges(ch: SimpleChanges): void {
    if (ch['profile']?.currentValue) {
      this.profileForm.patchValue({
        firstName: this.profile?.firstName ?? '',
        lastName: this.profile?.lastName ?? '',
        email: this.profile?.email ?? ''
      });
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

  onSave(): void {
    console.log('Save clicked', this.profileForm.value, this.passwordForm.value);
  }
}
