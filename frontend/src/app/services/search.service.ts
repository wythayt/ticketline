import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

import { PerformanceResultDto } from '../dtos/search/performance-result.dto';
import { PerformanceSearchDto } from '../dtos/search/performance-search.dto';
import { EventSearchDto } from '../dtos/search/event-search.dto';
import { LocationResultDto } from '../dtos/search/location-result.dto';
import { OrganisationResultDto } from '../dtos/search/organisation-result.dto';

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface EventSearchResultDto {
  id: number;
  title: string;
  description?: string;
  category?: string;
  image?: string;
  organizationName?: string;
  fromPrice?: number;
}

export interface PerformancesByEventIdsRequest {
  eventIds: number[];
  date?: string;
  time?: string;
  city?: string;
  venue?: string;
  minPrice?: number;
  maxPrice?: number;
}

@Injectable({ providedIn: 'root' })
export class SearchService {
  private readonly baseUrl = `${environment.apiBaseUrl}/search`;

  constructor(private readonly http: HttpClient) {}

  // Backend: POST body = EventSearchDto, paging = query params (page/size)
  searchEvents(criteria: EventSearchDto, page = 0, size = 12): Observable<Page<EventSearchResultDto>> {
    const params = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http.post<Page<EventSearchResultDto>>(`${this.baseUrl}/events`, criteria, { params });
  }

  // Backend: POST body = PerformanceSearchDto, paging = query params (page/size)
  searchPerformances(criteria: PerformanceSearchDto, page = 0, size = 12): Observable<Page<PerformanceResultDto>> {
    const params = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http.post<Page<PerformanceResultDto>>(`${this.baseUrl}/performances`, criteria, { params });
  }

  // Backend: POST body = PerformancesByEventIdsRequest, returns List<PerformanceResultDto>
  searchPerformancesByEventIds(body: PerformancesByEventIdsRequest): Observable<PerformanceResultDto[]> {
    return this.http.post<PerformanceResultDto[]>(`${this.baseUrl}/performances/by-event-ids`, body);
  }

  searchArtists(query: string): Observable<OrganisationResultDto[]> {
    const params = new HttpParams().set('query', query);
    return this.http.get<OrganisationResultDto[]>(`${this.baseUrl}/organizations`, { params });
  }

  searchLocations(city: string, venue: string): Observable<LocationResultDto[]> {
    let params = new HttpParams();
    if (city) params = params.set('city', city);
    if (venue) params = params.set('venue', venue);
    return this.http.get<LocationResultDto[]>(`${this.baseUrl}/locations`, { params });
  }
}
