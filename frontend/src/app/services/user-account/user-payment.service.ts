import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {Globals} from "../../global/globals";
import {PaymentMethodDto} from "../../dtos/user-account/payment-method.dto";
import {AddPaymentMethodRequest} from "../../dtos/user-account/add-payment-method.request";

@Injectable({providedIn: 'root'})
export class UserPaymentService {
  private readonly base = `${this.globals.backendUri}/api/account/payment-methods`;

  constructor(private http: HttpClient, private globals: Globals) {
  }

  list(): Observable<PaymentMethodDto[]> {
    return this.http.get<PaymentMethodDto[]>(`${this.base}`);
  }

  add(req: AddPaymentMethodRequest): Observable<PaymentMethodDto> {
    return this.http.post<PaymentMethodDto>(`${this.base}`, req);
  }

  delete(paymentRef: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/${encodeURIComponent(paymentRef)}`);
  }
}
