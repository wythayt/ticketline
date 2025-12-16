import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-standing-modal',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './standing-modal.component.html',
  styleUrls: ['./standing-modal.component.scss']
})
export class StandingModalComponent {

  @Input() available: number = 0;
  @Input() price: number = 0;

  @Output() confirm = new EventEmitter<number>();
  @Output() close = new EventEmitter<void>();

  amount: number = 1;

  increase(): void {
    if (this.amount < this.available) {
      this.amount++;
    }
  }

  decrease(): void {
    if (this.amount > 1) {
      this.amount--;
    }
  }

  submit(): void {
    this.confirm.emit(this.amount);
  }

  closeModal(): void {
    this.close.emit();
  }

  get totalPrice(): string {
    return (this.amount * this.price).toFixed(2);
  }
}
