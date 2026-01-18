import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {Router, RouterModule} from '@angular/router';

import {NewsService} from '../../../services/news.service';
import {NewsSummaryDto} from '../../../dtos/news/news-summary';
import {NewsCardComponent} from '../news-card/news-card.component';

@Component({
  selector: 'app-news-past',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    NewsCardComponent
  ],
  templateUrl: './news-past.component.html',
  styleUrls: ['./news-past.component.scss']
})
export class NewsPastComponent implements OnInit {

  news: NewsSummaryDto[] = [];
  loading = false;
  error: string | null = null;

  constructor(
    private readonly newsService: NewsService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    this.loadPastNews();
  }

  /**
   * Loads all read (archived) news for current user
   */
  private loadPastNews(): void {
    this.loading = true;
    this.error = null;

    this.newsService.getPast().subscribe({
      next: (items) => {
        this.news = items ?? [];
        this.loading = false;
      },
      error: () => {
        this.error = 'Could not load archived news.';
        this.loading = false;
      }
    });
  }

  openDetail(id: number): void {
    this.router.navigate(['/news', id]);
  }
}
