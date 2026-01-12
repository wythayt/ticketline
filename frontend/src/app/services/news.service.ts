import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { NewsSummaryDto } from '../dtos/news/news-summary';

@Injectable({
  providedIn: 'root'
})
export class NewsService {

  private readonly baseUrl = '/api/news';

  constructor(private http: HttpClient) {}

  /**
   * Loads unread (current) news for the authenticated user.
   */
  getCurrentNews(): Observable<NewsSummaryDto[]> {
    return this.http.get<NewsSummaryDto[]>(`${this.baseUrl}/current`);
  }

  /**
   * Loads past (read) news for the authenticated user.
   */
  getPastNews(): Observable<NewsSummaryDto[]> {
    return this.http.get<NewsSummaryDto[]>(`${this.baseUrl}/past`);
  }
}
