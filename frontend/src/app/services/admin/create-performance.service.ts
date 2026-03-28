import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, switchMap, map, of, throwError } from 'rxjs';

import { environment } from '../../../environments/environment';
import { CreatePerformanceRequest, VenueType } from '../../dtos/admin/create-performance-request';
import { EventDto } from '../../dtos/event';

@Injectable({
  providedIn: 'root'
})
export class CreatePerformanceService {

  // Base URL for all event-related endpoints
  private readonly baseUrl = `${environment.apiBaseUrl}/events`;
  private readonly searchUrl = `${environment.apiBaseUrl}/search`;

  constructor(private http: HttpClient) {}

  /**
   * Load all events so that admin can attach a performance to an existing event.
   */
  getEventTitles(): Observable<string[]> {
    return this.http.get<string[]>(`${this.baseUrl}/titles`);
  }

  /**
   * Load full event objects so the UI can resolve titles to ids locally.
   */
  getEvents(): Observable<EventDto[]> {
    return this.http.get<EventDto[]>(`${this.baseUrl}`);
  }

  /**
   * Resolve event id by its title.
   */
  getEventIdByTitle(title: string): Observable<number | null> {
    return this.http.post<Page<EventSearchResultDto>>(`${this.searchUrl}/events`, { name: title })
      .pipe(
        map(page => page?.content?.[0]?.id ?? null),
        switchMap(eventId => {
          if (!eventId) {
            return of(null);
          }
          return this.getEventById(eventId).pipe(map(event => event.id));
        })
      );
  }

  /**
   * Fetch full event details by id (EventEndpoint.getEventById).
   */
  getEventById(eventId: number): Observable<EventDto> {
    const params = new HttpParams().set('eventId', eventId.toString());
    return this.http.get<EventDto>(`${this.baseUrl}/event`, { params });
  }

  /**
   * Create a performance and then its venue configuration.
   * Returns the created performance id once everything is successful.
   */
  createPerformanceWithVenue(data: CreatePerformanceRequest): Observable<number> {
    // Build payload matching backend PerformanceCreationDto
    const perfPayload = {
      eventId: data.eventId,
      date: data.date,
      time: data.time,
      city: data.city,
      venue: data.venue
    };

    // 1) Create the performance (must happen before any venue creation)
    return this.http.post<number>(`${this.baseUrl}/createPerformance`, perfPayload)
      .pipe(
        switchMap((performanceId: number) => {
          if (!performanceId || performanceId <= 0) {
            return throwError(() => new Error('Invalid performance id returned from createPerformance.'));
          }
          // 2) Create venue (standing / seated / sector)
          return this.createVenue(performanceId, data.venueType, data)
            .pipe(
              switchMap(() => new Observable<number>(observer => {
                observer.next(performanceId);
                observer.complete();
              }))
            );
        })
      );
  }

  /**
   * Dispatch venue creation to the correct backend endpoint.
   */
  private createVenue(
    performanceId: number,
    type: VenueType,
    data: CreatePerformanceRequest
  ): Observable<void> {

    if (type === 'STANDING') {
      const params = new HttpParams()
        .set('performanceId', performanceId.toString())
        .set('price', (data.standingPrice ?? 0).toString())
        .set('capacity', (data.standingCapacity ?? 0).toString());

      return this.http.post<void>(`${this.baseUrl}/createStandingVenue`, null, { params });
    }

    if (type === 'SEATED') {
      const prices = data.seatedPrices ?? [];
      let params = new HttpParams()
        .set('performanceId', performanceId.toString());

      // Spring can bind repeated "prices" into double[]
      prices.forEach(p => {
        params = params.append('prices', p.toString());
      });

      return this.http.post<void>(`${this.baseUrl}/createSeatedVenue`, null, { params });
    }

    // SECTOR
    const capacities = data.sectorCapacities ?? [];
    const prices = data.sectorPrices ?? [];

    let params = new HttpParams()
      .set('performanceId', performanceId.toString());

    capacities.forEach(c => {
      params = params.append('capacities', c.toString());
    });

    prices.forEach(p => {
      params = params.append('prices', p.toString());
    });

    return this.http.post<void>(`${this.baseUrl}/createSectorVenue`, null, { params });
  }
}

interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

interface EventSearchResultDto {
  id: number;
  title: string;
}
