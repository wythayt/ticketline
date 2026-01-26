import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-hero-banner',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './hero-banner.component.html',
  styleUrls: ['./hero-banner.component.scss'],
})
export class HeroBannerComponent {
  constructor(private router: Router) {}

  goToEvents() {
    this.router.navigate(['/events']);
  }

  goToMerch() {
    this.router.navigate(['/merch']);
  }
}
