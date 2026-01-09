import {Component, Input} from '@angular/core';

@Component({
  selector: 'app-forgot-password-sent',
  templateUrl: './forgot-password-sent.component.html',
  styleUrls: ['./forgot-password-sent.component.scss']
})
export class ForgotPasswordSentComponent {

  @Input() email: string | null = null;

  canResend = false;
  resendCountdown = 30;

  onEditEmail(): void {
    // TODO: navigate back to forgot-password form
  }

  onResend(): void {
    // TODO: trigger resend via forgot-password flow
  }
}
