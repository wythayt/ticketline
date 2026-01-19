import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';

import { NewsService } from '../../../services/news.service';
import { NewsSummaryDto } from '../../../dtos/news/news-summary';
import { NewsCardComponent } from '../news-card/news-card.component';

/**
 * Displays archived (read) news for the current user with pagination.
 */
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

  // Pagination state for archived news
  pageIndex = 0;
  pageSize = 5;
  totalElements = 0;
  totalPages = 0;

  constructor(
    private readonly newsService: NewsService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    this.loadPastNews();
  }

  /**
   * Loads a page of archived news for the current user.
   */
  private loadPastNews(): void {
    this.loading = true;
    this.error = null;

    this.newsService.getPast(this.pageIndex, this.pageSize).subscribe({
      next: (page) => {
        this.news = page.content ?? [];
        this.totalElements = page.totalElements;
        this.totalPages = page.totalPages;
        this.pageIndex = page.number;
        this.pageSize = page.size;
        this.loading = false;
      },
      error: () => {
        this.error = 'Could not load archived news.';
        this.loading = false;
      }
    });
  }

  /**
   * Navigates to the previous page if possible.
   */
  prevPage(): void {
    if (this.pageIndex > 0) {
      this.pageIndex--;
      this.loadPastNews();
    }
  }

  /**
   * Navigates to the next page if possible.
   */
  nextPage(): void {
    if (this.pageIndex + 1 < this.totalPages) {
      this.pageIndex++;
      this.loadPastNews();
    }
  }

  openDetail(id: number): void {
    this.router.navigate(['/news', id]);
  }
}
