import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../environments/environment';
import { EventDto } from '../dtos/event';
import {PerformanceDto} from "../dtos/performance-event";

@Injectable({
  providedIn: 'root'
})
export class EventsService {

  private readonly base = `${environment.apiBaseUrl}/events`;
  private readonly assetsBase = environment.assetsBaseUrl;

  constructor(private http: HttpClient) {}

  getAll(): Observable<EventDto[]> {
    return this.http.get<EventDto[]>(this.base)
      .pipe(map(events => events.map(e => this.withImageUrl(e))));
  }

  getTop10(): Observable<EventDto[]> {
    return this.http.get<EventDto[]>(this.base + '/top10')
      .pipe(map(events => events.map(e => this.withImageUrl(e))));
  }

  getById(id: number): Observable<EventDto> {
    return this.http.get<EventDto>(`${this.base}/event`, {
      params: { eventId: id }
    }).pipe(map(event => this.withImageUrl(event)));
  }

  getPerformances(id: number): Observable<PerformanceDto[]> {
    return this.http.get<PerformanceDto[]>(`${this.base}/allPerformances`, {
      params: { eventId: id }
    });
  }

  private withImageUrl(event: EventDto): EventDto {
    if (!event.image) {
      return event;
    }
    if (event.image.startsWith('http://') || event.image.startsWith('https://')) {
      return event;
    }
    const normalized = event.image.startsWith('/') ? event.image : `/${event.image}`;
    if (normalized.startsWith('/media/')) {
      return { ...event, image: normalized };
    }
    const prefix = this.assetsBase.endsWith('/') ? this.assetsBase.slice(0, -1) : this.assetsBase;
    return { ...event, image: `${prefix}${normalized}` };
  }
}
