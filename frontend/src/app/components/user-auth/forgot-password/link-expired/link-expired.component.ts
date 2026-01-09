import {Component} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {UserAuthService} from "../../../../services/user-auth/user-auth.service";

@Component({
  selector: 'app-link-expired',
  templateUrl: './link-expired.component.html',
  styleUrls: ['./link-expired.component.scss']
})
export class LinkExpiredComponent {

  form: FormGroup;
  isSubmitting = false;

  constructor(
    private fb: FormBuilder,
    private auth: UserAuthService
  ) {
    this.form = this.fb.group({
      email: ['', [Validators.required, Validators.email]]
    });
  }

  submit(): void {
    // TODO: call auth.forgotPassword() to request a new link
  }
}
