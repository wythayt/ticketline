import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TicketScanViewDto } from '../dtos/ticket-scan-view.dto';

@Injectable({ providedIn: 'root' })
export class TicketScanApiService {
  constructor(private http: HttpClient) {}

  getScanView(ticketNumber: string): Observable<TicketScanViewDto> {
    return this.http.get<TicketScanViewDto>(
      `/scan/${encodeURIComponent(ticketNumber)}`
    );
  }
}
