import { Component, EventEmitter, Input, Output } from '@angular/core';
import { switchMap } from 'rxjs';
import { MatDialog } from '@angular/material/dialog';
import { CartItemDto } from '../../../dtos/cart-item';
import { JournalService } from '../../../services/journal.service';
import {
  ConfirmCancelDialogComponent,
  ConfirmCancelDialogData
} from '../confirm-cancel-dialog/confirm-cancel-dialog.component';

@Component({
  selector: 'app-journal-ticket',
  templateUrl: './journal-ticket.component.html',
  styleUrl: './journal-ticket.component.scss',
  standalone: false
})
export class JournalTicketComponent {
  @Input() item!: CartItemDto;
  @Input() showPdf = true;
  @Input() showCancel = true;
  @Input() showBuy = false;
  @Input() showReservationUntil = false;
  @Input() reservationUntil?: string;
  @Input() useCancellationPdf = false;
  @Input() useRelease = false;
  @Output() canceled = new EventEmitter<number>();
  @Output() buy = new EventEmitter<number>();
  @Output() released = new EventEmitter<number>();

  constructor(
    private journalService: JournalService,
    private dialog: MatDialog
  ) {}

  get month() {
    const date = new Date(this.item.date);
    return date
      .toLocaleDateString('en-US', { month: 'short' })
      .toUpperCase();
  }

  get day() {
    const date = new Date(this.item.date);
    return date.getDate();
  }

  get formattedDateTime() {
    const date = new Date(this.item.date);
    const dayOfWeek = date.toLocaleDateString('en-US', { weekday: 'short' });
    const time = date.toLocaleTimeString('en-US', {
      hour: '2-digit',
      minute: '2-digit',
      hour12: false
    });
    return `${dayOfWeek}. ${time}`;
  }

  get formattedPrice() {
    return this.item.price.toFixed(2);
  }

  get canCancel(): boolean {
    if (!this.item?.date) return false;
    const eventTime = new Date(this.item.date).getTime();
    if (Number.isNaN(eventTime)) return false;

    return eventTime - Date.now() > 24 * 60 * 60 * 1000;
  }

  get categorySummary() {
    const categories = this.item.categories;
    if (!categories) return null;

    const entries = Object.entries(categories).filter(
      (entry): entry is [string, number] =>
        Boolean(entry[0]) && typeof entry[1] === 'number' && entry[1] > 0
    );
    if (!entries.length) return null;

    return entries
      .map(([category, count]) => {
        if (category.toLowerCase().includes('standing')) return 'Standing Area';
        return `${category} x${count}`;
      })
      .join(', ');
  }

  onDownloadReceipt(): void {
    if (!this.item?.id) {
      return;
    }

    const popup = window.open('', '_blank');

    this.journalService.getReceiptId(this.item.id).pipe(
      switchMap(receiptId => this.useCancellationPdf
        ? this.journalService.getCancellationReceiptPdf(receiptId)
        : this.journalService.getReceiptPdf(receiptId)
      )
    ).subscribe({
      next: (pdfBlob) => {
        const url = URL.createObjectURL(pdfBlob);
        if (popup) {
          popup.location.href = url;
          popup.focus();
        } else {
          window.open(url, '_blank');
        }
        setTimeout(() => URL.revokeObjectURL(url), 10000);
      },
      error: (err) => {
        if (popup) {
          popup.close();
        }
        console.error('[journal] failed to load receipt pdf', err);
      }
    });
  }

  onCancel(): void {
    if (!this.item?.id) {
      return;
    }

    if (this.useRelease) {
      this.confirmRelease();
      return;
    }

    const ref = this.dialog.open<ConfirmCancelDialogComponent, ConfirmCancelDialogData, boolean>(
      ConfirmCancelDialogComponent,
      {
        width: '520px',
        autoFocus: false,
        restoreFocus: true,
        disableClose: true,
        panelClass: 'tl-dialog-surface',
        data: {
          title: 'Cancel ticket',
          message: 'Are you sure you want to cancel this ticket? This action cannot be undone.',
          confirmText: 'CANCEL TICKET',
          cancelText: 'KEEP TICKET'
        }
      }
    );

    ref.afterClosed().subscribe(ok => {
      if (!ok) return;

      this.journalService.cancelTicket(this.item.id).subscribe({
        next: () => {
          this.canceled.emit(this.item.id);
        },
        error: (err) => {
          console.error('[journal] failed to cancel ticket', err);
        }
      });
    });
  }

  private confirmRelease(): void {
    const ref = this.dialog.open<ConfirmCancelDialogComponent, ConfirmCancelDialogData, boolean>(
      ConfirmCancelDialogComponent,
      {
        width: '520px',
        autoFocus: false,
        restoreFocus: true,
        disableClose: true,
        panelClass: 'tl-dialog-surface',
        data: {
          title: 'Cancel reservation',
          message: 'Are you sure you want to cancel this reservation?',
          confirmText: 'CANCEL',
          cancelText: 'KEEP RESERVATION'
        }
      }
    );

    ref.afterClosed().subscribe(ok => {
      if (!ok || !this.item?.id) return;

      this.journalService.releaseTicket(this.item.id).subscribe({
        next: () => {
          this.released.emit(this.item.id);
        },
        error: (err) => {
          console.error('[journal] failed to release ticket', err);
        }
      });
    });
  }

  onBuy(): void {
    if (!this.item?.id) {
      return;
    }

    this.buy.emit(this.item.id);
  }
}
