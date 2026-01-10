import {Component, OnDestroy, OnInit} from '@angular/core';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';
import {NgIf} from '@angular/common';
import {NotificationService} from "../../../../core/notification.service";

@Component({
  selector: 'app-forgot-password-sent',
  templateUrl: './forgot-password-sent.component.html',
  styleUrls: ['./forgot-password-sent.component.scss'],
  imports: [
    NgIf,
    RouterLink
  ]
})
export class ForgotPasswordSentComponent implements OnInit, OnDestroy {

  email: string | null = null;

  canResend = false;
  resendCountdown = 30;
  private timerId: number | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private notify: NotificationService
  ) {
  }

  ngOnInit(): void {
    this.email = this.route.snapshot.queryParamMap.get('email');
    this.startCountdown();
  }

  ngOnDestroy(): void {
    if (this.timerId !== null) {
      window.clearInterval(this.timerId);
      this.timerId = null;
    }
  }

  private startCountdown(): void {
    this.canResend = false;
    this.resendCountdown = 30;

    if (this.timerId !== null) {
      window.clearInterval(this.timerId);
    }

    this.timerId = window.setInterval(() => {
      this.resendCountdown--;

      if (this.resendCountdown <= 0) {
        this.canResend = true;
        if (this.timerId !== null) {
          window.clearInterval(this.timerId);
          this.timerId = null;
        }
      }
    }, 1000);
  }

  onEditEmail(): void {
    this.router.navigate(
      ['/forgot-password'],
      {
        queryParams: this.email ? {email: this.email} : {}
      }
    );
  }

  onResend(): void {
    if (!this.canResend) return;
    // TODO: call real forgot-password endpoint
    this.notify.success(
      'If an account exists for this email, a reset link was sent.'
    );
    this.startCountdown();
  }
}
