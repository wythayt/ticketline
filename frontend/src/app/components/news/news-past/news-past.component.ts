import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

import { NewsSummaryDto } from '../../../dtos/news/news-summary';
import { NewsService } from '../../../services/news.service';
import { NewsCardComponent } from '../news-card/news-card.component';

@Component({
  selector: 'app-news-past',
  standalone: true,
  imports: [CommonModule, NewsCardComponent],
  templateUrl: './news-past.component.html',
  styleUrls: ['./news-past.component.scss']
})
export class NewsPastComponent implements OnInit {

  loading = false;
  news: NewsSummaryDto[] = [];

  constructor(
    private readonly newsService: NewsService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.newsService.getPast().subscribe({
      next: data => {
        this.news = data ?? [];
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  openNews(id: number): void {
    this.router.navigate(['/news', id]);
  }
}
