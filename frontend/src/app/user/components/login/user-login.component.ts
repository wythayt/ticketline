import {Component} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {UserAuthService} from '../../services/user-auth.service';

@Component({
  selector: 'app-user-login',
  templateUrl: './user-login.component.html',
  standalone: false,
  styleUrls: ['./user-login.component.scss']
})
export class UserLoginComponent {

  form: FormGroup = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]]
  }, {updateOn: 'change'});

  submitted = false;

  constructor(
    private fb: FormBuilder,
    private auth: UserAuthService
  ) {
  }

  submit(): void {
    this.submitted = true;

    if (this.form.invalid) {
      return;
    }
  }

  get f() {
    return this.form.controls;
  }
}
