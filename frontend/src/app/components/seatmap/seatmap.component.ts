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

  constructor(
    private route: ActivatedRoute,
    private seatmapService: SeatmapService,
    private eventsService: EventsService,
    private location: Location
  ) {}

  ngOnInit() {
    const performanceId = Number(this.route.snapshot.paramMap.get('performanceId'));
    this.seatmapService.getSeatmap(performanceId)
      .subscribe(dto => this.seatmap = dto);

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
    console.log('Selected seats: ', seatIds);
    // next buySeat / reserveSeat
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
}
