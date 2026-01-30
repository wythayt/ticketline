import { Component, OnInit } from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import { EventsService } from '../../services/events.service';
import { CommonModule, DatePipe, NgFor, NgIf } from "@angular/common";
import { EventDto } from "../../dtos/event";
import { PerformanceDto } from "../../dtos/performance-event";
import {SeatmapService} from "../../services/seatmap.service";
import {StandingModalComponent} from "../seatmap/standing-modal/standing-modal.component";
import {UserAuthService} from '../../services/user-auth/user-auth.service';
import {NotificationService} from "../../core/notification.service";


@Component({
  selector: 'app-performances',
  templateUrl: './performances.component.html',
  imports: [
    DatePipe,
    CommonModule,
    NgFor,
    StandingModalComponent
  ],
  styleUrls: ['./performances.component.scss']
})
export class PerformancesComponent implements OnInit {

  event?: EventDto;
  performances: PerformanceDto[] = [];
  loading = true;
  showStandingModal = false;
  standingAvailable = 0;
  standingPrice = 0;
  standingPerformanceId!: number;


  constructor(
    private route: ActivatedRoute,
    private eventsService: EventsService,
    private seatmapService: SeatmapService,
    private router: Router,
    private userAuthService: UserAuthService,
    private notify: NotificationService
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


  goToTickets(perf: PerformanceDto) {
    if (!this.userAuthService.isAuthenticated()) {
      this.notify.loginToGetAccess("Please log in to purchase tickets.");
      return;
    }
      this.seatmapService.getSeatmap(perf.performanceId)
        .subscribe(sm => {
          if (sm.type === 'STANDING') {
            this.openStandingModal(sm, perf.performanceId);
          } else {
            this.router.navigate(['/seatmap', perf.performanceId]);
          }
        });

  }

  openStandingModal(sm: any, performanceId: number) {
    this.standingPerformanceId = performanceId;
    this.standingAvailable = sm.sectors[0].available;
    this.standingPrice = sm.sectors[0].price;
    this.showStandingModal = true;
  }

  onStandingConfirm(amount: number) {
    console.log('Standing tickets amount:', amount);
    // cartService.addStanding(performanceId, amount)

    this.showStandingModal = false;
  }

  closeStandingModal() {
    this.showStandingModal = false;
  }
}
