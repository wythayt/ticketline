import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { NewsSummaryDto } from '../dtos/news/news-summary';
import { NewsDetailDto } from '../dtos/news/news-detail';

@Injectable({
  providedIn: 'root'
})
export class NewsService {

  private readonly baseUrl = '/api/news';

  constructor(private http: HttpClient) {}

  /**
   * Loads public news list (for guests).
   * No auth required.
   */
  getPublicNews(): Observable<NewsSummaryDto[]> {
    return this.http.get<NewsSummaryDto[]>(`${this.baseUrl}`);
  }

  /**
   * Loads unread (current) news for the authenticated user.
   */
  getCurrentNews(): Observable<NewsSummaryDto[]> {
    return this.http.get<NewsSummaryDto[]>(`${this.baseUrl}/current`);
  }

  /**
   * Loads past (read) news for the authenticated user.
   */
  getPast(): Observable<NewsSummaryDto[]> {
    return this.http.get<NewsSummaryDto[]>(`${this.baseUrl}/past`);
  }

  /**
   * Loads single news entry by id for authenticated users.
   */
  getDetail(id: number): Observable<NewsDetailDto> {
    return this.http.get<NewsDetailDto>(`${this.baseUrl}/${id}`);
  }

  /**
   * Loads single public news entry by id (for guests).
   * Должен ходить на публичный эндпоинт на backend'е.
   */
  getPublicDetail(id: number): Observable<NewsDetailDto> {
    return this.http.get<NewsDetailDto>(`${this.baseUrl}/public/${id}`);
    // если у тебя другой URL на backend'е – поправь здесь
  }
}
