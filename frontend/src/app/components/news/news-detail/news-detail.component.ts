import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';

import { NewsService } from '../../../services/news.service';
import { NewsDetailDto } from '../../../dtos/news/news-detail';
import { UserAuthService } from '../../../services/user-auth/user-auth.service';

@Component({
  selector: 'app-news-detail',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './news-detail.component.html',
  styleUrls: ['./news-detail.component.scss']
})
export class NewsDetailComponent implements OnInit {

  loading = false;
  error: string | null = null;
  news: NewsDetailDto | null = null;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly newsService: NewsService,
    private readonly auth: UserAuthService
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    const id = idParam ? Number(idParam) : NaN;

    if (!id || Number.isNaN(id)) {
      // invalid id → go back to overview
      this.router.navigate(['/news']);
      return;
    }

    this.loadNews(id);
  }

  private loadNews(id: number): void {
    this.loading = true;
    this.error = null;

    const source$ = this.auth.isAuthenticated()
      ? this.newsService.getDetail(id)
      : this.newsService.getPublicDetail(id);

    source$.subscribe({
      next: (dto) => {
        this.news = dto;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.error = 'Could not load news entry.';
      }
    });
  }

  get heroImageUrl(): string | null {
    if (this.news?.imageUrl.startsWith("/media/")) {
      return this.news?.imageUrl || null;
    }
    return "/media/" + this.news?.imageUrl || null;
  }

  get paragraphs(): string[] {
    if (!this.news?.fullText) {
      return [];
    }

    return this.news.fullText
      .split(/\r?\n\r?\n|\r?\n/)
      .map(p => p.trim())
      .filter(p => p.length > 0);
  }
}
