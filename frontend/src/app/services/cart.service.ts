import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { CartItemDto } from '../dtos/cart-item';

@Injectable({
  providedIn: 'root'
})
export class CartService {
  private readonly cartCountSubject = new BehaviorSubject<number>(0);
  readonly cartCount$ = this.cartCountSubject.asObservable();

  constructor(private http: HttpClient) {}

  getItems(): Observable<CartItemDto[]> {
    return this.http.get<CartItemDto[]>(`/api/cart`).pipe(
      tap((items) => this.updateCartCount(items))
    );
  }

  deleteItem(cartItemId: number): Observable<void> {
    return this.http.post<void>(
      '/api/cart/delete',
      null,
      {
        params: { cartItemId: cartItemId.toString() }
      }
    ).pipe(tap(() => this.refreshCartCount()));
  }

  checkout(): Observable<void> {
    return this.http.post<void>(`/api/cart/checkout`, {}).pipe(
      tap(() => this.refreshCartCount())
    );
  }

  reserveTickets(): Observable<void> {
    return this.http.post<void>(`/api/cart/reserveTickets`, {}).pipe(
      tap(() => this.refreshCartCount())
    );
  }

  buyReservedTicket(ticketId: number): Observable<number> {
    return this.http.post<number>(
      '/api/journal/buyReserved',
      null,
      {
        params: { ticketId: ticketId.toString() }
      }
    ).pipe(tap(() => this.refreshCartCount()));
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
    ).pipe(tap(() => this.refreshCartCount()));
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
    ).pipe(tap(() => this.refreshCartCount()));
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
    ).pipe(tap(() => this.refreshCartCount()));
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
    ).pipe(tap(() => this.refreshCartCount()));
  }

  refreshCartCount(): void {
    this.http.get<CartItemDto[]>(`/api/cart`).subscribe({
      next: (items) => this.updateCartCount(items),
      error: () => this.cartCountSubject.next(0)
    });
  }

  adjustCartCount(delta: number): void {
    if (!Number.isFinite(delta) || delta === 0) return;
    const next = Math.max(0, this.cartCountSubject.value + delta);
    this.cartCountSubject.next(next);
  }

  private updateCartCount(items: CartItemDto[] | null | undefined): void {
    const count = (items ?? []).reduce((sum, item) => {
      const qty = item.quantity ?? 0;
      return sum + Math.max(0, qty);
    }, 0);
    this.cartCountSubject.next(count);
  }
}
