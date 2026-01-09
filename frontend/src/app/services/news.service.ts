import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { NewsSummaryDto } from '../dtos/news/news-summary';
import { NewsDetailDto } from '../dtos/news/news-detail';

@Injectable({
  providedIn: 'root'
})
export class NewsService {

  constructor() {}

  getCurrentNews(): Observable<NewsSummaryDto[]> {
    // TODO: replace with real HTTP call
    return of([]);
  }

  getPastNews(): Observable<NewsSummaryDto[]> {
    // TODO: replace with real HTTP call
    return of([]);
  }

  getNewsById(id: string): Observable<NewsDetailDto | null> {
    // TODO: replace with real HTTP call
    return of(null);
  }
}
