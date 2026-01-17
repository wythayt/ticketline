import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { EventDto } from '../dtos/event';
import {PerformanceDto} from "../dtos/performance-event";

@Injectable({
  providedIn: 'root'
})
export class EventsService {

  private readonly base = `${environment.apiBaseUrl}/events`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<EventDto[]> {
    return this.http.get<EventDto[]>(this.base);
  }

  getTop10(): Observable<EventDto[]> {
    return this.http.get<EventDto[]>(this.base + '/top10');
  }

  getById(id: number): Observable<EventDto> {
    return this.http.get<EventDto>(`${this.base}/event`, {
      params: { eventId: id }
    });
  }

  getPerformances(id: number): Observable<PerformanceDto[]> {
    return this.http.get<PerformanceDto[]>(`${this.base}/allPerformances`, {
      params: { eventId: id }
    });
  }
}
