import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CheckoutDto } from '../dtos/checkout';

@Injectable({
  providedIn: 'root'
})
export class CheckoutService {

  private readonly baseUrl = '/api/checkout';

  constructor(private http: HttpClient) {}

  startCheckout(): Observable<number> {
    return this.http.post<number>(this.baseUrl, {});
  }

  getCheckout(checkoutId: number): Observable<CheckoutDto> {
    return this.http.get<CheckoutDto>(`${this.baseUrl}/${checkoutId}`);
  }

  pay(checkoutId: number, email: string): Observable<void> {
    return this.http.post<void>(
      `${this.baseUrl}/${checkoutId}/pay`,
      { email }
    );
  }

  cancel(checkoutId: number): Observable<void> {
    return this.http.post<void>(
      `${this.baseUrl}/${checkoutId}/cancel`,
      {}
    );
  }
}
