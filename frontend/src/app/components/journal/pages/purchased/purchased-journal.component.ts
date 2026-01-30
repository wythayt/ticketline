import { Component, OnInit } from '@angular/core';
import { CartItemDto } from '../../../../dtos/cart-item';
import { JournalService } from '../../../../services/journal.service';

@Component({
  selector: 'app-purchased-journal',
  templateUrl: './purchased-journal.component.html',
  styleUrls: ['./purchased-journal.component.scss'],
  standalone: false
})
export class PurchasedJournalComponent implements OnInit {

  tickets: CartItemDto[] = [];

  page = 0;
  size = 10;
  totalPages = 0;

  loading = false;
  error = false;

  constructor(private journalService: JournalService) {}

  ngOnInit() {
    this.loadPage(0);
  }

  loadPage(page: number) {
    this.loading = true;
    this.error = false;

    this.journalService.getPurchasedTickets(page, this.size).subscribe({
      next: response => {
        this.page = response.number;
        this.totalPages = response.totalPages;
        this.tickets = this.sortTickets(response.content);
        this.loading = false;
      },
      error: err => {
        console.error('[journal] failed to load purchased tickets', err);
        this.loading = false;
        this.error = true;
      }
    });
  }

  prevPage() {
    if (this.page === 0) return;
    this.loadPage(this.page - 1);
  }

  nextPage() {
    if (this.page + 1 >= this.totalPages) return;
    this.loadPage(this.page + 1);
  }

  removeTicket(ticketId: number) {
    this.tickets = this.tickets.filter(ticket => ticket.id !== ticketId);
  }

  private sortTickets(tickets: CartItemDto[]): CartItemDto[] {
    return [...tickets].sort((a, b) => {
      const aTime = a.date ? Date.parse(a.date) : Number.POSITIVE_INFINITY;
      const bTime = b.date ? Date.parse(b.date) : Number.POSITIVE_INFINITY;
      const aValue = Number.isNaN(aTime) ? Number.POSITIVE_INFINITY : aTime;
      const bValue = Number.isNaN(bTime) ? Number.POSITIVE_INFINITY : bTime;
      return aValue - bValue;
    });
  }
}
