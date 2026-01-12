import {Component, Renderer2, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {NotificationService} from '../../../core/notification.service';
import {emailValidator} from '../validators/email.validator';
import {NavigationStart, Router, RouterLink, ActivatedRoute} from '@angular/router';
import {NgIf} from '@angular/common';
import {UserAuthService} from "../../../services/user-auth/user-auth.service";

@Component({
  selector: 'app-forgot-password-page',
  templateUrl: './forgot-password-page.component.html',
  imports: [
    ReactiveFormsModule,
    NgIf,
    RouterLink
  ],
  styleUrls: ['./forgot-password-page.component.scss']
})
export class ForgotPasswordPageComponent implements OnInit {

  form: FormGroup = this.fb.group({
    email: ['', [Validators.required, emailValidator]]
  }, {updateOn: 'change'});

  submitted = false;
  loading = false;

  constructor(
    private fb: FormBuilder,
    private notify: NotificationService,
    private router: Router,
    private renderer: Renderer2,
    private route: ActivatedRoute,
    private auth: UserAuthService
  ) {
    router.events.subscribe(ev => {
      if (ev instanceof NavigationStart) {
        const page = document.querySelector('.forgot-page');

        if (page && ev.url === '/login') {
          page.classList.add('leaving');
        }
      }
    });
  }

  ngOnInit(): void {
    const emailFromQuery = this.route.snapshot.queryParamMap.get('email');
    if (emailFromQuery) {
      this.form.patchValue({email: emailFromQuery});
    }
  }

  submit(): void {
    this.submitted = true;

    if (this.form.invalid || this.loading) {
      return;
    }

    this.loading = true;

    const email = this.form.value.email;

    this.auth.forgotPassword({email})
      .subscribe({
        next: (res) => {
          this.loading = false;
          this.notify.success(res.message ?? 'If an account exists for this email, a reset link was sent.');

          this.router.navigate(
            ['/forgot-password/sent'],
            {queryParams: {email}}
          );
        },
        error: (err) => {
          this.loading = false;
          const msg = err?.error?.message || 'Could not process password reset request. Please try again.';
          this.notify.error(msg);
        }
      });
  }


  get f() {
    return this.form.controls;
  }

  goBack(): void {
    const container = document.querySelector('.forgot-page');
    if (!container) {
      this.router.navigate(['/login']);
      return;
    }

    this.renderer.addClass(container, 'leaving');

    const onAnimationEnd = () => {
      container.removeEventListener('animationend', onAnimationEnd);
      this.router.navigate(['/login']);
    };

    container.addEventListener('animationend', onAnimationEnd);
  }

  onLoginClick(event: MouseEvent): void {
    event.preventDefault();
    this.goBack();
  }
}
