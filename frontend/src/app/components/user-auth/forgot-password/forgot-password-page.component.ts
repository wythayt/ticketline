import {Component, Renderer2} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {NotificationService} from '../../../core/notification.service';
import {emailValidator} from '../validators/email.validator';
import {NavigationStart, Router, RouterLink} from "@angular/router";
import {NgIf} from "@angular/common";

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
export class ForgotPasswordPageComponent {

  form: FormGroup = this.fb.group({
    email: ['', [Validators.required, emailValidator]]
  }, {updateOn: 'change'});

  submitted = false;
  loading = false;

  constructor(
    private fb: FormBuilder,
    private notify: NotificationService,
    private router: Router,
    private renderer: Renderer2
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

  submit(): void {
    this.submitted = true;

    if (this.form.invalid || this.loading) {
      return;
    }

    this.loading = true;
    //TODO
    // this.auth.forgotPassword({ email: this.form.value.email }).subscribe()
    setTimeout(() => {
      this.loading = false;
      const email = this.form.value.email;
      this.router.navigate(
        ['/forgot-password/sent'],
        {queryParams: {email}}
      );
    }, 400);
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
    event.preventDefault(); // prevent instant navigation
    this.goBack(); // run the animation and then router.navigate('/login')
  }
}
