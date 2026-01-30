import {Component, Inject} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from '@angular/material/dialog';
import {MatButtonModule} from '@angular/material/button';

export interface ConfirmPaymentDialogData {
  title: string;
  message: string;
  confirmText?: string;
  cancelText?: string;
}

@Component({
  selector: 'app-confirm-payment-dialog',
  standalone: true,
  imports: [MatDialogModule, MatButtonModule],
  templateUrl: './confirm-payment-dialog.component.html',
  styleUrls: ['./confirm-payment-dialog.component.scss']
})
export class ConfirmPaymentDialogComponent {
  submitting = false;
  constructor(
    private ref: MatDialogRef<ConfirmPaymentDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: ConfirmPaymentDialogData) {
  }

  get confirmLabel(): string {
    return this.data.confirmText ?? 'PAY';
  }

  get cancelLabel(): string {
    return this.data.cancelText ?? 'CANCEL';
  }

  close(result: boolean) {
    if (result && this.submitting) return;
    if (result) this.submitting = true;
    this.ref.close(result);
  }
}
