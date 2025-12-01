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
  films: EventDto[] = []; // empty
  showAllConcerts = false;

  constructor(private eventsService: EventsService) {}

  ngOnInit(): void {
    this.loadEvents();
  }

  loadEvents() {
    this.eventsService.getAll().subscribe({
      next: (events) => {
        console.log("BACKEND EVENTS:", events);

        // temporarily — all events are considered concerts
        this.concerts = events;

        // categories later:
        // this.concerts = data.filter(e => e.category === 'CONCERT');
        // this.films = data.filter(e => e.category === 'FILM');
      },
      error: error => {
        console.error("ERROR LOADING EVENTS:", error);
      }
    });
  }

}

