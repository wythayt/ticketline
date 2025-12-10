import { Component, EventEmitter, Input, Output } from '@angular/core';
// @ts-ignore
import { SeatDto } from '../../../models/seat.dto';

@Component({
  selector: 'app-seatmap-seated',
  templateUrl: './seatmap-seated.component.html',
  styleUrls: ['./seatmap-seated.component.scss']
})
export class SeatmapSeatedComponent {

  @Input() seats: SeatDto[] | null = null;

  @Output() seatSelected = new EventEmitter<number[]>();

  selectedSeatIds: number[] = [];

  // group seats in rows
  get rows() {
    if (!this.seats) return [];

    const grouped = new Map<number, SeatDto[]>();

    this.seats.forEach(seat => {
      if (!grouped.has(seat.row)) {
        grouped.set(seat.row, []);
      }
      grouped.get(seat.row)!.push(seat);
    });

    // sort in a row with a seat number
    grouped.forEach(seats => seats.sort((a, b) => a.number - b.number));

    return Array.from(grouped.entries()).sort((a, b) => a[0] - b[0]);
  }

  toggleSeat(seat: SeatDto) {
    if (seat.booked) return;

    if (this.selectedSeatIds.includes(seat.id)) {
      this.selectedSeatIds = this.selectedSeatIds.filter(id => id !== seat.id);
    } else {
      this.selectedSeatIds.push(seat.id);
    }

    this.seatSelected.emit(this.selectedSeatIds);
  }

  isSelected(id: number): boolean {
    return this.selectedSeatIds.includes(id);
  }
}
