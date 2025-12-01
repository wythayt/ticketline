import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { EventsService } from '../../services/events.service';
import { EventPerformances } from '../../dtos/performance-event';
import {DatePipe} from "@angular/common";

@Component({
  selector: 'app-performances',
  templateUrl: './performances.component.html',
  imports: [
    DatePipe
  ],
  styleUrls: ['./performances.component.scss']
})
export class PerformancesComponent implements OnInit {

  event?: EventPerformances;
  loading = true;

  constructor(
    private route: ActivatedRoute,
    private eventsService: EventsService
  ) {}

  ngOnInit(): void {
    const eventId = Number(this.route.snapshot.paramMap.get('id'));

    this.eventsService.getById(eventId).subscribe(data => {
      console.log("BACKEND DATA:", data);
      this.event = data;
      this.loading = false;
    });
  }
}
