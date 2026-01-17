import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CartItemDto } from '../../../dtos/cart-item';
import {CommonModule} from "@angular/common";

@Component({
  selector: 'app-ticket',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './ticket.component.html',
  styleUrl: './ticket.component.scss',
})
export class TicketComponent {
  @Input() item!: CartItemDto;
  @Output() delete = new EventEmitter<number>();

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

    const entries = Object.entries(categories).filter(
      (entry): entry is [string, number] =>
        Boolean(entry[0]) && typeof entry[1] === 'number' && entry[1] > 0
    );
    if (!entries.length) return null;

    return entries
      .map(([category, count]) => {
        const normalized = category.toLowerCase();
        if (normalized === 'standing' || normalized === 'standing area') return 'Standing Area';
        return `${category} x${count}`;
      })
      .join(', ');
  }

  onDelete() {
    this.delete.emit(this.item.id);
  }
}
