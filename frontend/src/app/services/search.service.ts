import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {PerformanceResultDto} from "../dtos/search/performance-result.dto";

export type SearchMode = 'EVENTS' | 'ARTISTS' | 'LOCATION' | 'TIME';

export interface EventDto {
  id: number;
  title: string;
  category: string;
  description?: string;
  duration?: number;
  organizationName?: string;
  image?: string;
}

export interface EventSearchDto {
  name?: string;
  category?: string;
  durationMinutes?: number;
  durationToleranceMinutes?: number;
  keyword?: string;
  query?: string;
}

export interface PerformanceSearchDto {
  eventName?: string;
  city?: string;
  venue?: string;

  date?: string;            // 'YYYY-MM-DD'
  dateToleranceDays?: number;

  time?: string;            // 'HH:mm'
  timeToleranceMinutes?: number;

  minPrice?: number;
  maxPrice?: number;

  query?: string;
}

export interface PerformancesByEventIdsRequest {
  eventIds: number[];

  city?: string;
  venue?: string;
  date?: string;
  time?: string;

  minPrice?: number;
  maxPrice?: number;
}


@Injectable({ providedIn: 'root' })
export class SearchService {
  private base = `${environment.apiBaseUrl}/search`;

  constructor(private http: HttpClient) {}

  // Events tab
  searchEvents(criteria: EventSearchDto): Observable<EventDto[]> {
    return this.http.post<EventDto[]>(`${this.base}/events`, criteria);
  }

  // Organisations tab
  searchArtists(query: string): Observable<{ organisationName: string }[]> {
    const params = new HttpParams().set('query', query);
    return this.http.get<{ organisationName: string }[]>(`${this.base}/organizations`, { params });
  }

  // Location tab
  searchLocations(city: string, venue: string): Observable<{ city: string; venue: string }[]> {
    let params = new HttpParams();
    if (city) params = params.set('city', city);
    if (venue) params = params.set('venue', venue);
    return this.http.get<{ city: string; venue: string }[]>(`${this.base}/locations`, { params });
  }

  // Time tab (like performances)
  searchPerformances(criteria: PerformanceSearchDto): Observable<any[]> {
    return this.http.post<any[]>(`${this.base}/performances`, criteria);
  }

  searchPerformancesByEventIds(
    body: PerformancesByEventIdsRequest
  ): Observable<PerformanceResultDto[]> {
    return this.http.post<PerformanceResultDto[]>(
      `${this.base}/performances/by-event-ids`,
      body
    );
  }

}
