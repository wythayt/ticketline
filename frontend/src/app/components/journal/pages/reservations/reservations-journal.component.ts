import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { CartItemDto } from '../../../../dtos/cart-item';
import { NotificationService } from '../../../../core/notification.service';
import { CartService } from '../../../../services/cart.service';
import { JournalService } from '../../../../services/journal.service';

@Component({
  selector: 'app-reservations-journal',
  templateUrl: './reservations-journal.component.html',
  styleUrls: ['./reservations-journal.component.scss'],
  standalone: false
})
export class ReservationsJournalComponent implements OnInit {

  tickets: CartItemDto[] = [];

  page = 0;
  size = 10;
  totalPages = 0;

  loading = false;
  error = false;

  constructor(
    private journalService: JournalService,
    private cartService: CartService,
    private notify: NotificationService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadPage(0);
  }

  loadPage(page: number) {
    this.loading = true;
    this.error = false;

    this.journalService.getReservedTickets(page, this.size).subscribe({
      next: response => {
        this.page = response.number;
        this.totalPages = response.totalPages;
        this.tickets = this.sortTickets(response.content);

        this.tickets.forEach(ticket => {
          this.journalService.getReservationExpiration(ticket.id).subscribe({
            next: expiration => {
              ticket.reservationUntil = expiration;
            },
            error: err => {
              console.error('[journal] failed to load reservation expiration', err);
            }
          });
        });

        this.loading = false;
      },
      error: err => {
        console.error('[journal] failed to load reserved tickets', err);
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

  onBuyTicket(ticketId: number): void {
    this.cartService.buyReservedTicket(ticketId).subscribe({
      next: (checkoutId: number) => {
        console.log('Checkout created with id:', checkoutId);
        this.router.navigate(['/checkout', checkoutId]);
      },
      error: (err) => {
        const message = err?.error?.message ?? 'Checkout failed. Please try again.';
        this.notify.error(message);
        console.error('Checkout failed', err);
      }
    });
  }

  onReleaseTicket(ticketId: number): void {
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
