import {Component} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {UpdateProfileRequest} from "../../../dtos/user-account/update-profile.request";
import {ChangePasswordRequest} from "../../../dtos/user-account/change-password.request";
import {UserAccountService} from "../../../services/user-account/user-account.service";

@Component({
  selector: 'app-user-account-edit',
  templateUrl: './user-account-edit.component.html',
  styleUrls: ['./user-account-edit.component.scss']
})
export class UserAccountEditComponent {
  profileForm: FormGroup;
  passwordForm: FormGroup;
  backendError: string | null = null;

  constructor(private fb: FormBuilder, private account: UserAccountService) {
    this.profileForm = this.fb.group({
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]]
    });

    this.passwordForm = this.fb.group({
      currentPassword: ['', Validators.required],
      newPassword: ['', Validators.required],
      confirmNewPassword: ['', Validators.required]
    });
  }

  submit(): void {
    if (this.profileForm.valid) {
      const req: UpdateProfileRequest = this.profileForm.value;
      this.account.updateProfile(req).subscribe();
    }
    if (this.passwordForm.valid) {
      const req: ChangePasswordRequest = this.passwordForm.value;
      this.account.changePassword(req).subscribe();
    }
  }

  cancel(): void {
    this.backendError = null;
    this.profileForm.reset();
    this.passwordForm.reset();
  }
}
