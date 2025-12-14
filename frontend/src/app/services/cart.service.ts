import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CartItemDto } from '../dtos/cart-item';

@Injectable({
  providedIn: 'root'
})
export class CartService {
  constructor(private http: HttpClient) {}

  getItems(userId: number): Observable<CartItemDto[]> {
    return this.http.get<CartItemDto[]>(`/api/cart?userId=${userId}`);
  }

  deleteItem(userId: number, performanceId: number): Observable<void> {
    return this.http.post<void>(`/api/cart/delete`, { userId, performanceId });
  }

  checkout(userId: number): Observable<void> {
    return this.http.post<void>(`/api/cart/checkout?userId=${userId}`, {});
  }

  getTotal(userId: number): Observable<number> {
    return this.http.get<number>(`/api/cart/total?userId=${userId}`);
  }
}
