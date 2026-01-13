import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {Router, RouterModule} from '@angular/router';

import {NewsService} from '../../../services/news.service';
import {NewsSummaryDto} from '../../../dtos/news/news-summary';
import {NewsCardComponent} from '../news-card/news-card.component';

@Component({
  selector: 'app-news-overview',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    NewsCardComponent
  ],
  templateUrl: './news-overview.component.html',
  styleUrls: ['./news-overview.component.scss']
})
export class NewsOverviewComponent implements OnInit {

  news: NewsSummaryDto[] = [];
  loading = false;
  error: string | null = null;

  constructor(
    private readonly newsService: NewsService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    this.loadCurrentNews();
  }

  /**
   * Loads all unread news for the current user.
   */
  private loadCurrentNews(): void {
    this.loading = true;
    this.error = null;

    this.newsService.getCurrentNews().subscribe({
      next: (items) => {
        // backend already returns only unread news
        this.news = items ?? [];
        this.loading = false;
      },
      error: () => {
        this.error = 'Could not load news. Please try again later.';
        this.loading = false;
      }
    });
  }

  /**
   * Navigates to detail page of given news.
   * @param id news identifier
   */
  openDetail(id: number): void {
    this.router.navigate(['/news', id]);
  }
}
