import {Component} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {UserAuthService} from '../../../services/user-auth/user-auth.service';
import {Router, ActivatedRoute} from "@angular/router";
import {LoginRequest, normalizeHttpError} from "../index";
import {emailValidator} from "../validators/email.validator";
import {passwordValidator} from "../validators/password.validator";
import {NotificationService} from "../../../core/notification.service";

@Component({
  selector: 'app-user-login',
  templateUrl: './user-login.component.html',
  standalone: false,
  styleUrls: ['./user-login.component.scss']
})
export class UserLoginComponent {

  form: FormGroup = this.fb.group({
    email: ['', [Validators.required, emailValidator]],
    password: ['', [Validators.required, passwordValidator]]
  }, {updateOn: 'change'});

  submitted = false;
  loading = false;
  showPassword = false;

  constructor(
    private fb: FormBuilder,
    private auth: UserAuthService,
    private router: Router,
    private route: ActivatedRoute,
    private notify: NotificationService
  ) {
  }

  submit(): void {
    this.submitted = true;

    if (this.form.invalid || this.loading) {
      return;
    }

    this.loading = true;

    const dto: LoginRequest = {
      email: this.form.value.email,
      password: this.form.value.password
    };

    this.auth.login(dto).subscribe({
      next: () => {
        this.loading = false;
        this.notify.success('Welcome back!');

        const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');

        if (this.auth.isAdmin()) {
          this.router.navigate(['/admin/resolve-issue']);
          return;
        }
        if (returnUrl) {
          this.router.navigateByUrl(returnUrl);
        } else {
          this.router.navigate(['/news']);
        }
      },
      error: (rawErr) => {
        this.loading = false;
        const err = normalizeHttpError(rawErr);

        if (rawErr.status === 423) {
          this.notify.accountLocked();
          return;
        }
        this.notify.error(err.message);
      }
    });
  }

  get f() {
    return this.form.controls;
  }
}
