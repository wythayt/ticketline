import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Data, Router, RouterModule } from '@angular/router';
import { Observable, Subscription, map } from 'rxjs';

import { NewsService } from '../../../services/news.service';
import { NewsSummaryDto } from '../../../dtos/news/news-summary';
import { NewsCardComponent } from '../news-card/news-card.component';
import { UserAuthService } from '../../../services/user-auth/user-auth.service';

type NewsMode = 'current' | 'past';

/**
 * Unified overview for "New" (current) and "Archived" (past) news.
 * Uses pagination for authenticated users and guests.
 */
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
export class NewsOverviewComponent implements OnInit, OnDestroy {

  news: NewsSummaryDto[] = [];
  loading = false;
  error: string | null = null;

  // Pagination state (shared between modes)
  pageIndex = 0;
  pageSize = 5;
  totalPages = 0;
  totalElements = 0;

  private mode: NewsMode = 'current';
  private routeSub?: Subscription;

  constructor(
    private readonly newsService: NewsService,
    private readonly auth: UserAuthService,
    private readonly router: Router,
    private readonly route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.routeSub = this.route.data.subscribe((data: Data) => {
      this.mode = (data['mode'] as NewsMode) ?? 'current';
      // Reset pagination when switching between "New" and "Archived" tabs.
      this.pageIndex = 0;
      this.loadNews();
    });
  }

  ngOnDestroy(): void {
    this.routeSub?.unsubscribe();
  }

  get isAuthenticated(): boolean {
    return this.auth.isAuthenticated();
  }

  get isPastMode(): boolean {
    return this.mode === 'past';
  }

  /**
   * Loads news according to the current mode and authentication status.
   */
  private loadNews(): void {
    this.loading = true;
    this.error = null;

    // Archived news require authentication
    if (!this.isAuthenticated && this.mode === 'past') {
      this.news = [];
      this.totalPages = 0;
      this.totalElements = 0;
      this.loading = false;
      this.error = 'Please log in to see archived news.';
      return;
    }

    let source$: Observable<NewsSummaryDto[]>;

    if (this.mode === 'past') {
      // Archived, authenticated: server-side pagination
      source$ = this.newsService.getPast(this.pageIndex, this.pageSize).pipe(
        map(page => this.applyPage(page))
      );
    } else {
      // mode === 'current'
      if (this.isAuthenticated) {
        // Current, authenticated: server-side pagination
        source$ = this.newsService.getCurrentNews(this.pageIndex, this.pageSize).pipe(
          map(page => this.applyPage(page))
        );
      } else {
        // Guests: public news are loaded via pageable endpoint (US 3.5)
        source$ = this.newsService.getPublicNews(this.pageIndex, this.pageSize).pipe(
          map(page => this.applyPage(page))
        );
      }
    }

    source$.subscribe({
      next: (items) => {
        this.news = items ?? [];
        this.loading = false;
      },
      error: () => {
        this.error = 'Could not load news. Please try again later.';
        this.loading = false;
      }
    });
  }

  private applyPage(page: { totalPages: number; totalElements: number; number: number; size: number; content?: NewsSummaryDto[] }): NewsSummaryDto[] {
    this.totalPages = page.totalPages ?? 0;
    this.totalElements = page.totalElements ?? 0;
    this.pageIndex = page.number ?? 0;
    this.pageSize = page.size ?? this.pageSize;
    return page.content ?? [];
  }

  /**
   * Moves to the previous page if possible.
   */
  prevPage(): void {
    if (this.pageIndex > 0) {
      this.pageIndex--;
      this.loadNews();
    }
  }

  /**
   * Moves to the next page if possible.
   */
  nextPage(): void {
    if (this.pageIndex + 1 < this.totalPages) {
      this.pageIndex++;
      this.loadNews();
    }
  }

  openDetail(id: number): void {
    this.router.navigate(['/news', id]);
  }
}
