import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Data, Router, RouterModule } from '@angular/router';
import { Subscription } from 'rxjs';

import { NewsService } from '../../../services/news.service';
import { NewsSummaryDto } from '../../../dtos/news/news-summary';
import { NewsCardComponent } from '../news-card/news-card.component';
import { UserAuthService } from '../../../services/user-auth/user-auth.service';

type NewsMode = 'current' | 'past';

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


  private loadNews(): void {
    this.loading = true;
    this.error = null;


    if (!this.isAuthenticated && this.mode === 'past') {
      this.news = [];
      this.loading = false;
      this.error = 'Please log in to see archived news.';
      return;
    }

    let source$;

    if (this.mode === 'past') {
      source$ = this.newsService.getPast();
    } else {
      // mode === 'current'
      source$ = this.isAuthenticated
        ? this.newsService.getCurrentNews()
        : this.newsService.getPublicNews();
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


  openDetail(id: number): void {
    if (!this.isAuthenticated) {
    }

    this.router.navigate(['/news', id]);
  }
}
