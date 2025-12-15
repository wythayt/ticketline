import {
  Component,
  EventEmitter,
  Input,
  Output,
  OnChanges,
  SimpleChanges
} from '@angular/core';
import { CommonModule, NgForOf, NgIf } from '@angular/common';
import { SectorDto } from '../../../dtos/seatmap/SectorDto';

@Component({
  selector: 'app-seatmap-sector',
  templateUrl: './seatmap-sector.component.html',
  styleUrls: ['./seatmap-sector.component.scss'],
  imports: [CommonModule, NgIf, NgForOf]
})
export class SeatmapSectorComponent implements OnChanges {

  @Input() sectors: SectorDto[] | null = null;

  @Output() sectorSelected = new EventEmitter<{ sectorId: number; amount: number }>();

  // ===== existing selection logic =====
  selectedSectorId: number | null = null;
  selectedAmount: number = 1;

  // ===== layout-specific fields  =====
  leftSectors: SectorDto[] = [];
  rightSectors: SectorDto[] = [];
  centerFanZone: SectorDto | null = null;
  centerBottom: SectorDto | null = null;

  // ===== lifecycle =====
  ngOnChanges(): void {
    if (!this.sectors || this.sectors.length === 0) {
      this.resetLayout();
      return;
    }

    // временно — чтобы увидеть ИМЕНА
    for (let i = 0; i < this.sectors.length; i++) {
      console.log(
        'index:', i,
        'id:', this.sectors[i].sectorId,
        'name:', this.sectors[i].name
      );
    }
    const ordered: SectorDto[] = [];

    const order = ['A','B','C','D','E','K','L','F','G','H','I','J'];

    for (let i = 0; i < order.length; i++) {
      for (let j = 0; j < this.sectors.length; j++) {
        if (this.sectors[j].name === order[i]) {
          ordered.push(this.sectors[j]);
          break;
        }
      }
    }
    this.leftSectors = this.sectors.slice(0, 5);   // A B C D E
    this.centerFanZone = this.sectors[5];          // K
    this.centerBottom = this.sectors[6];           // L
    this.rightSectors = this.sectors.slice(7, 12); // F G H I J
  }

  private resetLayout(): void {
    this.leftSectors = [];
    this.rightSectors = [];
    this.centerFanZone = null;
    this.centerBottom = null;
  }

  // ===== selection logic =====
  selectSector(sector: SectorDto): void {
    this.selectedSectorId = sector.sectorId;
    this.selectedAmount = 1;
    this.emitSelection();
  }

  updateAmount(delta: number): void {
    if (!this.selectedSectorId) return;

    this.selectedAmount += delta;

    const maxAvailable =
      this.sectors?.find(s => s.sectorId === this.selectedSectorId)?.available ?? 1;

    if (this.selectedAmount < 1) {
      this.selectedAmount = 1;
    }

    if (this.selectedAmount > maxAvailable) {
      this.selectedAmount = maxAvailable;
    }

    this.emitSelection();
  }

  emitSelection(): void {
    if (!this.selectedSectorId) return;

    this.sectorSelected.emit({
      sectorId: this.selectedSectorId,
      amount: this.selectedAmount
    });
  }

  // ===== used by info-box =====
  get selectedSector(): SectorDto | null {
    return this.sectors?.find(
      s => s.sectorId === this.selectedSectorId
    ) ?? null;
  }

  getSectorLabel(index: number): string {
    return String.fromCharCode(65 + index); // 65 = 'A'
  }
}
