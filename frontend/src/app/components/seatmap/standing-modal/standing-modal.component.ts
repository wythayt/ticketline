import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-standing-modal',
  standalone: true,
  templateUrl: './standing-modal.component.html',
  styleUrls: ['./standing-modal.component.scss']
})
export class StandingModalComponent {

  @Input() available: number = 0;
  @Output() close = new EventEmitter<void>();
  @Output() confirm = new EventEmitter<number>();

  amount: number = 1;

  increase() {
    if (this.amount < this.available) this.amount++;
  }

  decrease() {
    if (this.amount > 1) this.amount--;
  }

  submit() {
    this.confirm.emit(this.amount);
  }

  closeModal() {
    this.close.emit();
  }
}
