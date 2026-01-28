import { Component, OnInit } from '@angular/core';
import {CommonModule, NgIf, NgFor, NgForOf} from '@angular/common';
import {EventsService} from "../../services/events.service";
import {EventDto} from "../../dtos/event";
import {
  trigger,
  state,
  style,
  transition,
  animate
} from '@angular/animations';
import {RouterLink} from "@angular/router";

@Component({
  selector: 'app-events',
  templateUrl: './events.component.html',
  standalone: true,
  imports: [
    CommonModule,
    NgFor,
    NgForOf,
    RouterLink,
  ],
  styleUrls: ['./events.component.scss'],
  animations: [
    trigger('expandCollapse', [
      state('collapsed', style({
        height: '0px',
        opacity: 0,
        overflow: 'hidden'
      })),
      state('expanded', style({
        height: '*',
        opacity: 1,
        overflow: 'hidden'
      })),
      transition('collapsed <=> expanded', [
        animate('400ms ease-in-out')
      ])
    ])
  ]

})
export class EventsComponent implements OnInit {

  concerts: EventDto[] = [];
  theater: EventDto[] = [];
  sports: EventDto[] = [];
  comedy: EventDto[] = [];
  festival: EventDto[] = [];
  exhibition: EventDto[] = [];
  other: EventDto[] = [];

  // show more flags per category
  showAllConcerts = false;
  showAllTheater = false;
  showAllSports = false;
  showAllComedy = false;
  showAllFestival = false;
  showAllExhibition = false;
  showAllOther = false;

  constructor(private eventsService: EventsService) {}

  ngOnInit(): void {
    this.loadEvents();
  }

  loadEvents() {
    this.eventsService.getAll().subscribe({
      next: (events) => {
        console.log("BACKEND EVENTS:", events);

        const data = events ?? [];

        this.concerts = data.filter(e => (e as any).category === 'CONCERT');
        this.theater = data.filter(e => (e as any).category === 'THEATER');
        this.sports = data.filter(e => (e as any).category === 'SPORTS');
        this.comedy = data.filter(e => (e as any).category === 'COMEDY');
        this.festival = data.filter(e => (e as any).category === 'FESTIVAL');
        this.exhibition = data.filter(e => (e as any).category === 'EXHIBITION');
        this.other = data.filter(e => (e as any).category === 'OTHER');
      },
      error: error => {
        console.error("ERROR LOADING EVENTS:", error);
      }
    });
  }
}
