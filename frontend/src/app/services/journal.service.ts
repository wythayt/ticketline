import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map, tap } from 'rxjs';
import { JournalTicketDto } from '../dtos/journal-ticket';
import { CartItemDto } from '../dtos/cart-item';

@Injectable({
  providedIn: 'root'
})
export class JournalService {
  constructor(private http: HttpClient) {}

  getPurchasedTickets(): Observable<CartItemDto[]> {
    return this.http.get<JournalTicketDto[]>('/api/journal').pipe(
      tap(items => console.debug('[journal] purchased tickets response', items)),
      map(items => items.map(item => this.mapToCartItem(item)))
    );
  }

  getCanceledTickets(): Observable<CartItemDto[]> {
    return this.http.get<JournalTicketDto[]>('/api/journal/canceled').pipe(
      tap(items => console.debug('[journal] canceled tickets response', items)),
      map(items => items.map(item => this.mapToCartItem(item)))
    );
  }

  getPastTickets(): Observable<CartItemDto[]> {
    return this.http.get<JournalTicketDto[]>('/api/journal/past').pipe(
      tap(items => console.debug('[journal] past tickets response', items)),
      map(items => items.map(item => this.mapToCartItem(item)))
    );
  }

  getReservedTickets(): Observable<CartItemDto[]> {
    return this.http.get<JournalTicketDto[]>('/api/journal/reservations').pipe(
      tap(items => console.debug('[journal] reservations response', items)),
      map(items => items.map(item => this.mapToCartItem(item)))
    );
  }

  getReservationExpiration(ticketId: number): Observable<string> {
    return this.http.get<string>('/api/journal/reservationExpiration', {
      params: { ticketId: ticketId.toString() }
    });
  }

  getReceiptId(ticketId: number): Observable<number> {
    return this.http.get<number>('/api/journal/receiptId', {
      params: { ticketId: ticketId.toString() }
    });
  }

  getReceiptPdf(receiptId: number): Observable<Blob> {
    return this.http.get(`/api/invoices/${receiptId}/pdf`, {
      responseType: 'blob'
    });
  }

  getCancellationReceiptPdf(receiptId: number): Observable<Blob> {
    return this.http.get(`/api/invoice/cancellation/${receiptId}/pdf`, {
      responseType: 'blob'
    });
  }

  cancelTicket(ticketId: number): Observable<void> {
    return this.http.post<void>('/api/journal/cancel', null, {
      params: { ticketId: ticketId.toString() }
    });
  }

  releaseTicket(ticketId: number): Observable<void> {
    return this.http.post<void>('/api/journal/release', null, {
      params: { ticketId: ticketId.toString() }
    });
  }

  private mapToCartItem(item: JournalTicketDto): CartItemDto {
    const hasSeats = !!(item.seats && item.seats.length);
    const normalizedCategory = item.category && item.category.toLowerCase().includes('standing')
      ? 'Standing Area'
      : item.category;
    const categories = normalizedCategory && normalizedCategory.toLowerCase() !== 'seat' && !hasSeats
      ? { [normalizedCategory]: item.quantity }
      : undefined;

    return {
      id: item.id,
      title: item.title,
      place: item.place,
      date: item.data,
      price: item.price,
      quantity: item.quantity,
      unavailable: false,
      seats: item.seats ?? undefined,
      categories
    };
  }
}
