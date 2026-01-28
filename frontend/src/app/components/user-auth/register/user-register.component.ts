import {Component} from '@angular/core';
import {AbstractControl, FormBuilder, FormGroup, Validators} from '@angular/forms';
import {UserRegistrationService} from '../../../services/user-auth/user-registration.service';
import {NotificationService} from '../../../core/notification.service';
import {Router} from '@angular/router';
import {emailValidator} from "../validators/email.validator";
import {passwordValidator} from "../validators/password.validator";
import {nameValidator} from "../validators/name.validator";

@Component({
  selector: 'app-user-register',
  templateUrl: './user-register.component.html',
  styleUrls: ['./user-register.component.scss'],
  standalone: false
})
export class UserRegisterComponent {
  form: FormGroup = this.fb.group({
    firstName: ['', [Validators.required, nameValidator]],
    lastName: ['', [Validators.required, nameValidator]],
    email: ['', [Validators.required, emailValidator]],
    password: ['', [Validators.required, passwordValidator]],
    repeatPassword: ['', Validators.required]
  }, {validators: this.passwordMatch, updateOn: 'change'});

  submitted = false;
  loading = false;
  showPassword = false;
  showRepeatPassword = false;

  constructor(
    private fb: FormBuilder,
    private reg: UserRegistrationService,
    private notify: NotificationService,
    private router: Router
  ) {
  }

  submit(): void {
    this.submitted = true;
    if (this.form.invalid || this.loading) return;

    this.loading = true;
    const {firstName, lastName, email, password} = this.form.getRawValue();

    this.reg.register({firstName, lastName, email, password}).subscribe({
      next: () => {
        this.loading = false;
        this.notify.success('Account created. You can sign in now.');
        this.router.navigate(['/login']);
      },
      error: (err) => {
        this.loading = false;
        if (err?.status === 409) {
          this.notify.error('This email already exists.');
        } else if (err?.status === 422) {
          this.notify.error('Please check the form and try again.');
        } else {
          this.notify.error('Could not register. Try again later.');
        }
      }
    });
  }

  private passwordMatch(control: AbstractControl) {
    const p = control.get('password')?.value;
    const r = control.get('repeatPassword')?.value;
    return p === r ? null : {passwordMismatch: true};
  }

  get f() {
    return this.form.controls;
  }
}
