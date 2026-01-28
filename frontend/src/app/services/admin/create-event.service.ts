import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CreateEventRequest } from '../../dtos/admin/create-event-request';

@Injectable({
  providedIn: 'root'
})
export class CreateEventService {

  // Base URL of the EventEndpoint in the backend.
  private readonly baseUrl = '/api/events';

  constructor(private http: HttpClient) {}

  /**
   * Creates a new event and uploads its image.
   * Sends multipart/form-data with:
   *  - "data" part: JSON of CreateEventRequest
   *  - "image" part: optional image file
   *
   * Backend returns the ID (long) of the created event.
   */
  createEvent(request: CreateEventRequest, image: File | null): Observable<number> {
    const formData = new FormData();

    // JSON part must be called "eventCreationDto" (matches @RequestPart("eventCreationDto")).
    formData.append(
      'eventCreationDto',
      new Blob([JSON.stringify(request)], { type: 'application/json' })
    );

    // File part must be called "image" (matches @RequestPart("image")).
    // On the UI we treat image as required, but backend allows it to be null.
    if (image) {
      formData.append('image', image);
    }

    return this.http.post<number>(`${this.baseUrl}/createEvent`, formData);
  }
}
