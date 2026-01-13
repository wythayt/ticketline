import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';

import { NewsService } from '../../../services/news.service';
import { NewsDetailDto } from '../../../dtos/news/news-detail';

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
    private readonly newsService: NewsService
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

    this.newsService.getDetail(id).subscribe({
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
    return this.news?.imageUrl || null;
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
