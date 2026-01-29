import { Component, OnInit } from '@angular/core';
import { CartItemDto } from '../../../../dtos/cart-item';
import { JournalService } from '../../../../services/journal.service';

@Component({
  selector: 'app-canceled-journal',
  templateUrl: './canceled-journal.component.html',
  styleUrls: ['./canceled-journal.component.scss'],
  standalone: false
})
export class CanceledJournalComponent implements OnInit {
  tickets: CartItemDto[] = [];

  constructor(private journalService: JournalService) {}

  ngOnInit() {
    this.journalService.getCanceledTickets().subscribe({
      next: tickets => {
        this.tickets = this.sortTickets(tickets);
      },
      error: err => {
        console.error('[journal] failed to load canceled tickets', err);
      }
    });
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
