import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import {NotificationService} from "../../core/notification.service";
import { UnlockRequestService } from '../../services/unlock-request.service';
import {emailValidator} from "../user-auth/validators/email.validator";
import {Router, ActivatedRoute} from "@angular/router";

@Component({
  selector: 'app-unlock-request',
  templateUrl: './unlock-request.component.html',
  styleUrls: ['./unlock-request.component.scss'],
  standalone: false
})
export class UnlockRequestComponent {

  submitted = false;
  loading = false;
  sent = false;

  form = this.fb.group({
    email: ['', [Validators.required, emailValidator]]
  });

  constructor(
    private fb: FormBuilder,
    private unlockRequestService: UnlockRequestService,
    private notify: NotificationService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  submit(): void {
    this.submitted = true;

    if (this.form.invalid || this.loading) return;

    this.loading = true;

    this.unlockRequestService.create({
      email: this.form.value.email!
    }).subscribe({
      next: () => {
        this.loading = false;
        this.sent = true;
        this.notify.success('Request sent. An administrator will review it.');
        this.form.reset();
        this.submitted = false;
        const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
        if (returnUrl) {
          this.router.navigateByUrl(returnUrl);
        } else {
          this.router.navigate(['/']);
        }
      },
      error: () => {
        this.loading = false;
        this.notify.error('Failed to send unlock request.');
      }
    });
  }

  get f() {
    return this.form.controls;
  }
}
