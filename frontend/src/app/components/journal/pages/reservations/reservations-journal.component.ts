import { Component, OnInit } from '@angular/core';
import { CartItemDto } from '../../../../dtos/cart-item';
import { JournalService } from '../../../../services/journal.service';

@Component({
  selector: 'app-reservations-journal',
  templateUrl: './reservations-journal.component.html',
  styleUrls: ['./reservations-journal.component.scss'],
  standalone: false
})
export class ReservationsJournalComponent implements OnInit {
  tickets: CartItemDto[] = [];

  constructor(private journalService: JournalService) {}

  ngOnInit() {
    this.journalService.getReservedTickets().subscribe({
      next: tickets => {
        this.tickets = tickets;
      },
      error: err => {
        console.error('[journal] failed to load reserved tickets', err);
      }
    });
  }
}
