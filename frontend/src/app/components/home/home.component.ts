import {Component, OnInit} from '@angular/core';
import {AuthService} from '../../services/auth.service';
import { EventsService } from '../../services/events.service';
import {Router} from "@angular/router";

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
    private eventsService: EventsService,
    private router: Router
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

  openEvent(id: number) {
    this.router.navigate(['/events', id]);
  }

}
