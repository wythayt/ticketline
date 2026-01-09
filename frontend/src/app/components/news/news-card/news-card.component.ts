import { Component, Input } from '@angular/core';
import { NewsSummaryDto } from '../../../dtos/news/news-summary';

@Component({
  selector: 'app-news-card',
  templateUrl: './news-card.component.html',
  styleUrls: ['./news-card.component.scss']
})
export class NewsCardComponent {

  @Input() news!: NewsSummaryDto;

  constructor() {}
}
