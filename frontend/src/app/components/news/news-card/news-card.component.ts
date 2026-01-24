import { Component, Input } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { NewsSummaryDto } from '../../../dtos/news/news-summary';

@Component({
  selector: 'app-news-card',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './news-card.component.html',
  styleUrls: ['./news-card.component.scss']
})
export class NewsCardComponent {
  @Input() news!: NewsSummaryDto;

  get backgroundImageUrl(): string | null {
    if (this.news?.imageUrl.startsWith("/media/")) {
      return this.news?.imageUrl || null;
    }
    return "/media/" + this.news?.imageUrl || null;
  }
}
