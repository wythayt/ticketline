import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';
import { EventsService } from '../../services/events.service';
import { Router } from '@angular/router';
import { EventDto } from '../../dtos/event';
import { NewsService } from '../../services/news.service';
import { NewsSummaryDto } from '../../dtos/news/news-summary';
import { HeroBannerComponent } from './hero-banner/hero-banner.component';

type CategoryValue = 'ALL' | string;

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, HeroBannerComponent],
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
})
export class HomeComponent implements OnInit {
  highlights: EventDto[] = [];

  latestNews: NewsSummaryDto[] = [];
  isCategoryOpen = false;
  selectedCategory: CategoryValue = 'ALL';

  categories: { label: string; value: CategoryValue }[] = [
    { label: 'All', value: 'ALL' },
    { label: 'CONCERT', value: 'CONCERT' },
    { label: 'THEATER', value: 'THEATER' },
    { label: 'SPORTS', value: 'SPORTS' },
    { label: 'COMEDY', value: 'COMEDY' },
    { label: 'FESTIVAL', value: 'FESTIVAL' },
    { label: 'EXHIBITION', value: 'EXHIBITION' },
    { label: 'OTHER', value: 'OTHER' },
  ];

  constructor(
    public authService: AuthService,
    private eventsService: EventsService,
    private router: Router,
    private newsService: NewsService
  ) {}

  ngOnInit() {
    this.loadHighlights();
    this.loadLatestNews();
  }

  loadHighlights() {
    const categoryParam =
      this.selectedCategory === 'ALL' ? undefined : String(this.selectedCategory);

    this.eventsService.getTop10(categoryParam).subscribe({
      next: (data) => {
        console.log('TOP10 response length:', data?.length);
        console.log('TOP10 response:', data);
        this.highlights = (data ?? []).slice(0, 10);
      },
      error: (err) => {
        console.error('Error loading highlights', err);
        this.highlights = [];
      }
    });
  }

  toggleCategoryMenu() {
    this.isCategoryOpen = !this.isCategoryOpen;
  }

  selectCategory(value: CategoryValue) {
    this.selectedCategory = value;
    this.isCategoryOpen = false;
    this.loadHighlights();
  }

  openEvent(id: number) {
    this.router.navigate(['/events', id]);
  }

  get categoryButtonLabel(): string {
    const selected = this.categories.find(c => c.value === this.selectedCategory);
    if (!selected) return 'CATEGORY';
    return selected.value === 'ALL' ? 'CATEGORY' : selected.label;
  }

  loadLatestNews() {
    // Home page preview: take the latest 3 public news entries (paged endpoint).
    this.newsService.getLatestPublic(3).subscribe({
      next: (items) => {
        this.latestNews = items ?? [];
      },
      error: (err) => {
        console.error('Error loading latest news', err);
        this.latestNews = [];
      }
    });
  }

  goToNews() {
    this.router.navigate(['/news']);
  }

  openNewsDetail(id: number) {
    this.router.navigate(['/news', id]);
  }

  goToMerch() {
    this.router.navigate(['/merch']);
  }

  backgroundImageUrl(imageUrl: string): string | null {
    if (imageUrl.startsWith('/media/')) {
      return imageUrl || null;
    }
    return '/media/' + imageUrl || null;
  }
}
