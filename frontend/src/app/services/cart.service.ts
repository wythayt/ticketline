import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CartItemDto } from '../dtos/cart-item';

@Injectable({
  providedIn: 'root'
})
export class CartService {
  constructor(private http: HttpClient) {}

  getItems(): Observable<CartItemDto[]> {
    return this.http.get<CartItemDto[]>(`/api/cart`);
  }

  deleteItem(cartItemId: number): Observable<void> {
    return this.http.post<void>(
      '/api/cart/delete',
      null,
      {
        params: { cartItemId: cartItemId.toString() }
      }
    );
  }

  checkout(): Observable<void> {
    return this.http.post<void>(`/api/cart/checkout`, {});
  }

  reserveTickets(): Observable<void> {
    return this.http.post<void>(`/api/cart/reserveTickets`, {});
  }

  buyReservedTicket(ticketId: number): Observable<number> {
    return this.http.post<number>(
      '/api/journal/buyReserved',
      null,
      {
        params: { ticketId: ticketId.toString() }
      }
    );
  }

  getTotal(): Observable<number> {
    return this.http.get<number>(`/api/cart/total`);
  }

  getRewardPointsTotal(): Observable<number> {
    return this.http.get<number>(`/api/cart/rewardPointsTotal`);
  }

  getRewardPointsDiscount(): Observable<number> {
    return this.http.get<number>(`/api/cart/pointsDiscount`);
  }

  setRewardPointsDiscount(points: number): Observable<void> {
    return this.http.post<void>(
      '/api/cart/pointsDiscount',
      null,
      { params: { points: points.toString() } }
    );
  }


  addStanding(performanceId: number, quantity: number) {
    return this.http.post<void>(
      '/api/cart/addStanding',
      null,
      {
        params: {
          performanceId: performanceId.toString(),
          quantity: quantity.toString()
        }
      }
    );
  }

  addSeats(performanceId: number, seatIds: number[]) {
    return this.http.post<void>(
      '/api/cart/addSeats',
      null,
      {
        params: {
          performanceId: performanceId.toString(),
          seatIds: seatIds.map(id => id.toString())
        }
      }
    );
  }

  addSector(performanceId: number, sectorId: number, quantity: number) {
    return this.http.post<void>(
      '/api/cart/addSector',
      null,
      {
        params: {
          performanceId: performanceId.toString(),
          sectorId: sectorId.toString(),
          quantity: quantity.toString()
        }
      }
    );
  }

}
