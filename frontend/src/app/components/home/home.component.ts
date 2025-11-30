import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';
import { EventsService } from '../../services/events.service';
import { Router } from "@angular/router";
import { EventDto } from '../../dtos/event';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule],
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
        console.log("BACKEND DATA:", data);
        this.highlights = data.slice(0, 10);
        console.log("HIGHLIGHTS:", this.highlights);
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
