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

  constructor(private journalService: JournalService) {}

  ngOnInit() {
    this.journalService.getPurchasedTickets().subscribe({
      next: tickets => {
        this.tickets = tickets;
      },
      error: err => {
        console.error('[journal] failed to load purchased tickets', err);
      }
    });
  }

  removeTicket(ticketId: number) {
    this.tickets = this.tickets.filter(ticket => ticket.id !== ticketId);
  }
}
