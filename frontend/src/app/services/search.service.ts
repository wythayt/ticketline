import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';

import { OrganisationResultDto } from '../dtos/search/organisation-result.dto';
import { LocationResultDto } from '../dtos/search/location-result.dto';
import { PerformanceResultDto } from '../dtos/search/performance-result.dto';
import { EventSearchDto } from '../dtos/search/event-search.dto';
import { PerformanceSearchDto } from '../dtos/search/performance-search.dto';
import { EventDto } from '../dtos/event';
import { EventCategory } from '../dtos/search/search.enums';

@Injectable({
  providedIn: 'root',
})
export class SearchService {
  private readonly baseUrl = `${environment.apiBaseUrl}/search`; // /api/search

  constructor(private http: HttpClient) {}

  // TODO: implement real endpoints + mappings later

  searchOrganizations(query: string): Observable<OrganisationResultDto[]> {
    throw new Error('Not implemented');
  }

  getEventsByOrganization(organizationName: string): Observable<EventDto[]> {
    throw new Error('Not implemented');
  }

  searchLocations(city?: string, venue?: string): Observable<LocationResultDto[]> {
    throw new Error('Not implemented');
  }

  getPerformancesByLocation(city: string, venue: string): Observable<PerformanceResultDto[]> {
    throw new Error('Not implemented');
  }

  searchEvents(criteria: EventSearchDto): Observable<EventDto[]> {
    throw new Error('Not implemented');
  }

  getPerformancesByEvent(eventId: number): Observable<PerformanceResultDto[]> {
    throw new Error('Not implemented');
  }

  searchPerformances(criteria: PerformanceSearchDto): Observable<PerformanceResultDto[]> {
    throw new Error('Not implemented');
  }

  filterPerformancesByPrice(minPrice?: number, maxPrice?: number): Observable<PerformanceResultDto[]> {
    throw new Error('Not implemented');
  }

  filterEventsByCategory(category: EventCategory): Observable<EventDto[]> {
    throw new Error('Not implemented');
  }
}
