import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { NewsSummaryDto } from '../dtos/news/news-summary';
import { NewsDetailDto } from '../dtos/news/news-detail';
import { Page } from '../dtos/page';

@Injectable({
  providedIn: 'root'
})
export class NewsService {

  private readonly baseUrl = '/api/news';

  constructor(private http: HttpClient) {}

  /**
   * Loads public news list (for guests).
   * No auth required.
   *
   * @param page zero-based page index
   * @param size page size
   */
  getPublicNews(page = 0, size = 5): Observable<Page<NewsSummaryDto>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);

    return this.http.get<Page<NewsSummaryDto>>(`${this.baseUrl}`, { params });
  }

  /**
   * Loads unread (current) news for the authenticated user with pagination.
   *
   * @param page zero-based page index
   * @param size page size
   */
  getCurrentNews(page = 0, size = 5): Observable<Page<NewsSummaryDto>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);

    return this.http.get<Page<NewsSummaryDto>>(`${this.baseUrl}/current`, { params });
  }

  /**
   * Loads read (archived) news for the authenticated user with pagination.
   *
   * @param page zero-based page index
   * @param size page size
   */
  getPast(page = 0, size = 5): Observable<Page<NewsSummaryDto>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);

    return this.http.get<Page<NewsSummaryDto>>(`${this.baseUrl}/past`, { params });
  }

  /**
   * Loads single news entry by id for authenticated users.
   * Opening detail marks news as read.
   */
  getDetail(id: number): Observable<NewsDetailDto> {
    return this.http.get<NewsDetailDto>(`${this.baseUrl}/${id}`);
  }

  /**
   * Loads single public news entry by id (for guests).
   * Guests: do not track read status.
   */
  getPublicDetail(id: number): Observable<NewsDetailDto> {
    return this.http.get<NewsDetailDto>(`${this.baseUrl}/public/${id}`);
  }

  /**
   * Loads latest public news entries for guest previews.
   */
  getLatestPublic(limit = 3): Observable<NewsSummaryDto[]> {
    return this.getPublicNews(0, limit).pipe(
      map(page => page.content ?? [])
    );
  }
}
