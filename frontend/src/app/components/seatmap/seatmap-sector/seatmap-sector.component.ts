import { Component, EventEmitter, Input, Output } from '@angular/core';
// @ts-ignore
import { SectorDto } from '../../../models/sector.dto';
import {CommonModule, NgForOf, NgIf} from "@angular/common";

@Component({
  selector: 'app-seatmap-sector',
  templateUrl: './seatmap-sector.component.html',
  styleUrls: ['./seatmap-sector.component.scss'],
  imports: [CommonModule, NgIf, NgForOf]
})
export class SeatmapSectorComponent {

  @Input() sectors: SectorDto[] | null = null;

  @Output() sectorSelected = new EventEmitter<{ sectorId: number; amount: number }>();

  selectedSectorId: number | null = null;
  selectedAmount: number = 1;

  selectSector(sector: SectorDto) {
    this.selectedSectorId = sector.sectorId;
    this.selectedAmount = 1;

    this.emitSelection();
  }

  updateAmount(delta: number) {
    if (!this.selectedSectorId) return;

    this.selectedAmount += delta;

    const maxAvailable = this.sectors?.find(s => s.sectorId === this.selectedSectorId)?.available ?? 1;

    if (this.selectedAmount < 1) this.selectedAmount = 1;
    if (this.selectedAmount > maxAvailable) this.selectedAmount = maxAvailable;

    this.emitSelection();
  }

  emitSelection() {
    if (this.selectedSectorId) {
      this.sectorSelected.emit({
        sectorId: this.selectedSectorId,
        amount: this.selectedAmount
      });
    }
  }

  get selectedSector() {
    return this.sectors?.find(s => s.sectorId === this.selectedSectorId) ?? null;
  }
}
