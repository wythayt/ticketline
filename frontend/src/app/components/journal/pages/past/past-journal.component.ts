import { Component, OnInit } from '@angular/core';
import { CartItemDto } from '../../../../dtos/cart-item';
import { JournalService } from '../../../../services/journal.service';

@Component({
  selector: 'app-past-journal',
  templateUrl: './past-journal.component.html',
  styleUrls: ['./past-journal.component.scss'],
  standalone: false
})
export class PastJournalComponent implements OnInit {
  tickets: CartItemDto[] = [];

  constructor(private journalService: JournalService) {}

  ngOnInit() {
    this.journalService.getCanceledTickets().subscribe({
      next: tickets => {
        this.tickets = tickets;
      },
      error: err => {
        console.error('[journal] failed to load canceled tickets', err);
      }
    });
  }
}
