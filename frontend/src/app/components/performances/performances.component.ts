import { Component, OnInit } from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import { EventsService } from '../../services/events.service';
import { CommonModule, DatePipe, NgFor, NgIf } from "@angular/common";
import { EventDto } from "../../dtos/event";
import { PerformanceDto } from "../../dtos/performance-event";
import {SeatmapService} from "../../services/seatmap.service";

@Component({
  selector: 'app-performances',
  templateUrl: './performances.component.html',
  imports: [
    DatePipe,
    CommonModule,
    NgFor
  ],
  styleUrls: ['./performances.component.scss']
})
export class PerformancesComponent implements OnInit {

  event?: EventDto;
  performances: PerformanceDto[] = [];
  loading = true;

  constructor(
    private route: ActivatedRoute,
    private eventsService: EventsService,
    private seatmapService: SeatmapService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const eventId = Number(this.route.snapshot.paramMap.get('id'));

    // 1) Load event info
    this.eventsService.getById(eventId).subscribe(event => {
      console.log("EVENT:", event);
      this.event = event;
    });

    // 2) Load event performances
    this.eventsService.getPerformances(eventId).subscribe(perfs => {
      console.log("PERFORMANCES:", perfs);
      this.performances = perfs;
      this.loading = false;
    });
  }

  formatTime(time: string): string {
    return time.substring(0, 5); // "09:04"
  }


  goToTickets(performanceId: number) {
    this.seatmapService.getSeatmap(performanceId).subscribe(seatmap => {
      console.log("SEATMAP:", seatmap);

      switch (seatmap.type) {
        case 'SEATED':
          this.router.navigate(['/tickets', performanceId, 'seated']);
          break;
        case 'SECTOR':
          this.router.navigate(['/tickets', performanceId, 'sector']);
          break;
        case 'STANDING':
          this.router.navigate(['/tickets', performanceId, 'standing']);
          break;
      }
    });
  }
}
