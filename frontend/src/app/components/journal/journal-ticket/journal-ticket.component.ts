import { Component, Input } from '@angular/core';
import { CartItemDto } from '../../../../dtos/cart-item';

@Component({
  selector: 'app-journal-ticket',
  templateUrl: './journal-ticket.component.html',
  styleUrl: './journal-ticket.component.scss',
  standalone: false
})
export class JournalTicketComponent {
  @Input() item!: CartItemDto;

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
    const price = this.item.unavailable ? 0 : this.item.price;
    return price.toFixed(2);
  }

  get categorySummary() {
    const categories = this.item.categories;
    if (!categories) return null;

    const entries = Object.entries(categories).filter(([c, n]) => c && n > 0);
    if (!entries.length) return null;

    return entries
      .map(([category, count]) => {
        if (category.toLowerCase() === 'standing') return 'Standing';
        return `${category} x${count}`;
      })
      .join(', ');
  }
}
