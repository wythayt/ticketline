
import {Component, OnInit} from "@angular/core";
import {ActivatedRoute} from "@angular/router";
import {SeatmapService} from "../../services/seatmap.service";
import {NgSwitch} from "@angular/common";
import {SeatMapDto} from "../../dtos/seatmap/SeatMapDto";
import {SeatmapSectorComponent} from "./seatmap-sector/seatmap-sector.component";


function SeatmapSeatedComponent() {

}

// @ts-ignore
@Component({
  selector: 'app-seatmap',
  imports: [
    NgSwitch,
    SeatmapSeatedComponent,
    SeatmapSectorComponent
  ],
  template: `
    <ng-container [ngSwitch]="seatmap?.type">
      <app-seatmap-seated
        *ngSwitchCase="'SEATED'"
        [seats]="seatmap?.seats"
        (seatSelected)="onSeatSelected($event)"
      />

      <app-seatmap-sector
        *ngSwitchCase="'SECTOR'"
        [sectors]="seatmap?.sectors"
        (sectorSelected)="onSectorSelected($event)"
      />

      <app-seatmap-standing
        *ngSwitchCase="'STANDING'"
        [available]="seatmap?.standingAvailable"
        (buyStanding)="onStandingSelected($event)"
      />
    </ng-container>
  `
})
export class SeatmapComponent implements OnInit {
  seatmap?: SeatMapDto;

  constructor(
    private route: ActivatedRoute,
    private seatmapService: SeatmapService
  ) {}

  ngOnInit() {
    const performanceId = Number(this.route.snapshot.paramMap.get('id'));
    this.seatmapService.getSeatmap(performanceId)
      .subscribe(dto => this.seatmap = dto);
  }

  onSeatSelected(seatId: number) { … }
  onSectorSelected(data: { sectorId: number, amount: number }) { … }
  onStandingSelected(amount: number) { … }
}
