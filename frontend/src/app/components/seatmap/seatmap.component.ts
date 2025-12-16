import {Component, Input, OnInit} from "@angular/core";
import { ActivatedRoute } from "@angular/router";
import {NgIf, NgForOf, CommonModule} from '@angular/common';
import { NgSwitch } from '@angular/common';
import { NgSwitchCase } from '@angular/common';
import { SeatmapService } from "../../services/seatmap.service";
import { SeatMapDto } from "../../dtos/seatmap/SeatMapDto";
import { Location } from '@angular/common';
import { SeatmapSeatedComponent } from "./seatmap-seated/seatmap-seated.component";
import { SeatmapSectorComponent } from "./seatmap-sector/seatmap-sector.component";
import { StandingModalComponent } from "./standing-modal/standing-modal.component";
import { PerformanceDto } from '../../dtos/performance-event';
import {EventsService} from "../../services/events.service";
import {SeatDto} from "../../dtos/seatmap/SeatDto";

@Component({
  selector: 'app-seatmap',
  standalone: true,
  imports: [
    NgSwitch,
    NgSwitchCase,
    NgIf,
    CommonModule,
    SeatmapSeatedComponent,
    SeatmapSectorComponent,
    StandingModalComponent,
  ],
  templateUrl: './seatmap.component.html',
  styleUrls: ['./seatmap.component.scss']
})
export class SeatmapComponent implements OnInit {

  seatmap?: SeatMapDto;
  @Input() performance!: PerformanceDto;
  selectedSeatIds: number[] = [];
  standingAvailable = 0;
  standingPrice = 0;
  standingAmount = 1;

  constructor(
    private route: ActivatedRoute,
    private seatmapService: SeatmapService,
    private eventsService: EventsService,
    private location: Location
  ) {}

  ngOnInit() {
    const performanceId = Number(this.route.snapshot.paramMap.get('performanceId'));

    this.seatmapService.getSeatmap(performanceId)
      .subscribe(dto => {
        this.seatmap = dto;

        if (
          dto.type === 'SECTOR' &&
          dto.sectors?.length === 1 &&
          dto.sectors[0].name === 'Standing Area'
        ) {
          this.standingAvailable = dto.sectors[0].available;
          this.standingPrice = dto.sectors[0].price;
        }
      });

    this.loadPerformance(performanceId);
  }


  private loadPerformance(performanceId: number): void {
    this.eventsService.getAll().subscribe(events => {
      for (const event of events) {


        this.eventsService.getPerformances(event.id)
          .subscribe(perfs => {

            const found = perfs.find(p =>
              p.performanceId === performanceId
            );

            if (found) {
              this.performance = found;
            }
          });
      }
    });
  }

  onSeatSelected(seatIds: number[]) {
    this.selectedSeatIds = seatIds;
  }

  onSectorSelected(data: { sectorId: number; amount: number }) {
    console.log('Selected sector: ', data);
    // seatmapService.buySector(...)
  }

  onStandingSelected(amount: number) {
    console.log('Standing amount: ', amount);
    // seatmapService.buyStanding(...)
  }

  onStandingClose() {
    // could use navigateBack() or just close modal
  }

  goBack(): void {
    this.location.back();
  }


  get selectedSeats(): SeatDto[] {
    if (!this.seatmap) return [];

    return this.seatmap.seats
      .filter(seat => this.selectedSeatIds.includes(seat.id));
  }

  get totalSeatPrice(): string {
    const total = this.selectedSeats.reduce((sum, s) => sum + s.price, 0);
    return total.toFixed(2);
  }


  addSeatsToCart() {
    console.log('Add seats to cart:', this.selectedSeats);
    // seatmapService.buySeat(...) or reserveSeat(...)
  }

  get isStanding(): boolean {
    return (
      this.seatmap?.type === 'STANDING' ||
      (
        this.seatmap?.type === 'SECTOR' &&
        this.seatmap?.sectors?.length === 1 &&
        this.seatmap.sectors[0].name === 'Standing Area'
      )
    );
  }

}
