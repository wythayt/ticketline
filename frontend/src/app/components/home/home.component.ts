import {Component, OnInit} from '@angular/core';
import {AuthService} from '../../services/auth.service';
import { EventsService } from '../../services/events.service';
import {Router} from "@angular/router";
import { EventDto } from '../../dtos/event';

@Component({
    selector: 'app-home',
    templateUrl: './home.component.html',
    styleUrls: ['./home.component.scss'],
})
export class HomeComponent implements OnInit {

  highlights: EventDto[] = [];

  constructor(
    public authService: AuthService,
    private eventsService: EventsService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadHighlights();
  }

  loadHighlights() {
    this.eventsService.getHighlights().subscribe({
      next: (data) => {
        this.highlights = data.slice(0, 10);
      },
      error: (err) => {
        console.error('Error loading highlights', err);
      }
    });
  }

  openEvent(id: number) {
    this.router.navigate(['/events', id]);
  }

}
