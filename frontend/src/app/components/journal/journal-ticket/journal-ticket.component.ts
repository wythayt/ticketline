import { Component, EventEmitter, Input, Output } from '@angular/core';
import { switchMap } from 'rxjs';
import { CartItemDto } from '../../../dtos/cart-item';
import { JournalService } from '../../../services/journal.service';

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
  @Input() useCancellationPdf = false;
  @Output() canceled = new EventEmitter<number>();

  constructor(private journalService: JournalService) {}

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

    this.journalService.cancelTicket(this.item.id).subscribe({
      next: () => {
        this.canceled.emit(this.item.id);
      },
      error: (err) => {
        console.error('[journal] failed to cancel ticket', err);
      }
    });
  }
}
