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

  private apiUrl = `${environment.api}/events`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<EventDto[]> {
    return this.http.get<EventDto[]>(this.apiUrl);
  }

  getHighlights(): Observable<EventDto[]> {
    return this.http.get<EventDto[]>(this.apiUrl);
  }

  getById(id: number): Observable<EventDto> {
    return this.http.get<EventDto>(`${this.apiUrl}/event`, {
      params: { eventId: id }
    });
  }

  getPerformances(id: number): Observable<PerformanceDto[]> {
    return this.http.get<PerformanceDto[]>(`${this.apiUrl}/allPerformances`, {
      params: { eventId: id }
    });
  }
}
