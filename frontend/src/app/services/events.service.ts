import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class EventsService {

  constructor(private http: HttpClient) {}

  getHighlights(): Observable<any[]> {
    // Temporary placeholder API
    return this.http.get<any[]>('/api/events/highlights');
  }
}
