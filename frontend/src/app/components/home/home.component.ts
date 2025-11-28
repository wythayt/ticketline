import {Component, OnInit} from '@angular/core';
import {AuthService} from '../../services/auth.service';
import { EventsService } from '../../services/events.service';

@Component({
    selector: 'app-home',
    templateUrl: './home.component.html',
    styleUrls: ['./home.component.scss'],
    standalone: false
})
export class HomeComponent implements OnInit {

  //TODO: CHANGE WITH HIGHLIGHT DTO
  highlights: any[] = [
    { id: 1 },
    { id: 2 },
    { id: 3 },
    { id: 4 },
    { id: 5 }
  ];

  constructor(
    public authService: AuthService,
    private eventsService: EventsService
  ) {}

  ngOnInit() {
    //this.loadHighlights();
  }

  loadHighlights() {
    this.eventsService.getHighlights().subscribe({
      next: (data) => {
        this.highlights = data;
      },
      error: (err) => {
        console.error('Error loading highlights', err);
      }
    });
  }

}
