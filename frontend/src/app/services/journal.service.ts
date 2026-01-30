import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map, tap } from 'rxjs';
import { JournalTicketDto } from '../dtos/journal-ticket';
import { CartItemDto } from '../dtos/cart-item';
import { Page } from '../dtos/page';


@Injectable({
  providedIn: 'root'
})
export class JournalService {
  constructor(private http: HttpClient) {}

  getPurchasedTickets(page = 0, size = 10): Observable<Page<CartItemDto>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    return this.http.get<Page<JournalTicketDto>>('/api/journal', { params }).pipe(
      tap(p => console.debug('[journal] purchased tickets response', p)),
      map(p => ({
        ...p,
        content: p.content.map(item => this.mapToCartItem(item))
      }))
    );
  }

  getCanceledTickets(page = 0, size = 10): Observable<Page<CartItemDto>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    return this.http.get<Page<JournalTicketDto>>('/api/journal/canceled', { params }).pipe(
      tap(p => console.debug('[journal] canceled tickets response', p)),
      map(p => ({
        ...p,
        content: p.content.map(item => this.mapToCartItem(item))
      }))
    );
  }

  getPastTickets(page = 0, size = 10): Observable<Page<CartItemDto>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    return this.http.get<Page<JournalTicketDto>>('/api/journal/past', { params }).pipe(
      tap(p => console.debug('[journal] past tickets response', p)),
      map(p => ({
        ...p,
        content: p.content.map(item => this.mapToCartItem(item))
      }))
    );
  }

  getReservedTickets(page = 0, size = 10): Observable<Page<CartItemDto>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    return this.http.get<Page<JournalTicketDto>>('/api/journal/reservations', { params }).pipe(
      tap(p => console.debug('[journal] reservations response', p)),
      map(p => ({
        ...p,
        content: p.content.map(item => this.mapToCartItem(item))
      }))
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
