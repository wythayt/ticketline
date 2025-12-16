import {Component, Inject} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from '@angular/material/dialog';
import {MatCheckboxModule} from '@angular/material/checkbox';
import {MatButtonModule} from '@angular/material/button';
import {FormsModule} from '@angular/forms';

export interface ConfirmDeleteDialogData {
  title: string;
  message: string;

}


@Component({
  selector: 'app-confirm-delete-dialog',
  standalone: true,
  imports: [MatDialogModule, MatCheckboxModule, MatButtonModule, FormsModule],
  template: `
    <header class="head">
      <div class="icon">
        <svg width="22" height="22" viewBox="0 0 24 24" aria-hidden="true" focusable="false">
          <path d="M1 21h22L12 2 1 21z" fill="#D64545"></path>
          <rect x="11" y="9" width="2" height="6" fill="#fff"/>
          <rect x="11" y="17" width="2" height="2" fill="#fff"/>
        </svg>
      </div>
      <h2 class="title">{{ data.title }}</h2>
    </header>

    <button class="close-btn" (click)="close(false)" aria-label="Close dialog">×</button>

    <div class="message">
      {{ data.message }}
    </div>

    <label class="ack">
      <mat-checkbox [(ngModel)]="ack" aria-label="Acknowledge irreversible action"></mat-checkbox>
      <span>I understand this action cannot be undone</span>
    </label>

    <div class="divider"></div>

    <footer class="actions">
      <button class="tl-btn outlined" type="button" (click)="close(false)">CANCEL</button>
      <button class="tl-btn warn" type="button" [disabled]="!ack" (click)="close(true)">DELETE</button>
    </footer>
  `,
  styles: [`
    :host {
      display: block;
      padding: 24px 28px;
      overflow: visible;
    }

    .head {
      display: grid;
      grid-template-columns: 36px 1fr;
      align-items: center;
      column-gap: 12px;
      margin-bottom: 12px;
    }

    .icon {
      height: 36px;
      width: 36px;
      display: grid;
      place-items: center;
      background: #FDECEC;
      border-radius: 4px;
    }

    .title {
      margin: 0;
      font-family: 'Outfit', sans-serif;
      font-weight: 800;
      font-size: 25px;
      letter-spacing: -0.02em;
      line-height: 1.1;
      color: #171615;
    }

    .message {
      margin: 12px 0 8px;
      font-size: 16px;
      line-height: 1.6;
      background: #FAF7F7;
      border: 1px solid #F0D7D7;
      border-radius: 4px;
      padding: 14px 16px;
    }

    .ack {
      display: flex;
      align-items: center;
      gap: 10px;
      margin: 10px 0 6px;
      font-weight: 600;
      cursor: pointer;
      user-select: none;
    }

    .divider {
      height: 1px;
      background: rgba(23, 22, 21, 0.08);
      margin: 18px 0 10px;
    }

    .actions {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
      margin-top: 6px;
    }

    .tl-btn {
      font-family: 'Outfit', sans-serif;
      font-weight: 800;
      font-size: 14px;
      letter-spacing: 0.4px;
      padding: 14px 28px;
      border-radius: 4px;
      text-transform: uppercase;
      min-width: 160px;
      line-height: 1;
      border: none;

      transition: none !important;
      transform: none !important;
      box-shadow: none !important;
    }

    .tl-btn.outlined {
      background: #fff;
      border: 2px solid #2c2825;
      color: #2c2825;
    }

    .tl-btn.outlined:hover {
      transform: translateY(-1px);
      box-shadow: 0 3px 8px rgba(0, 0, 0, .08);
    }

    .tl-btn.warn {
      background-color: #D64545;
      color: #fff;
    }

    .tl-btn.warn:hover {
      transform: translateY(-1px);
      box-shadow: 0 6px 14px rgba(214, 69, 69, .25);
    }

    .tl-btn.warn:disabled {
      opacity: .55;
      cursor: not-allowed;
      box-shadow: none;
      transform: none;
    }

    .close-btn {
      position: absolute;
      top: 12px;
      right: 12px;
      font-size: 35px;
      line-height: 1;
      border: none;
      background: transparent;
      cursor: pointer;
      padding: 4px;
      font-weight: 300;
      opacity: .6;
      transition: opacity .15s ease;
    }

    .close-btn:hover {
      opacity: 1;
    }

    .close-btn:focus {
      outline: none;
    }
  `]
})
export class ConfirmDeleteDialogComponent {
  ack = false;

  constructor(
    private ref: MatDialogRef<ConfirmDeleteDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: ConfirmDeleteDialogData) {
  }

  close(result: boolean) {
    this.ref.close(result);
  }
}
