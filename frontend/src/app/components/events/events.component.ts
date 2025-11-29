import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-events',
  templateUrl: './events.component.html',
  standalone: true,
  imports: [
   CommonModule,
  ],
  styleUrls: ['./events.component.scss']
})
export class EventsComponent implements OnInit {

  // TODO: Replace later with data from backend (EventDTO)
  concerts = [
    { id: 1, title: 'DAWN BLOOM', price: '$55' },
    { id: 2, title: 'SOLSTICE STEMS', price: '$30/Bunch' },
    { id: 3, title: 'WHISPER GREENS', price: '$120/Bunch' }
  ];

  films = [
    { id: 4, title: 'DAWN BLOOM', price: '$55' },
    { id: 5, title: 'SOLSTICE STEMS', price: '$30/Bunch' },
    { id: 6, title: 'WHISPER GREENS', price: '$120/Bunch' }
  ];

  constructor() {}

  ngOnInit(): void {}
}
