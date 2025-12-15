import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {Globals} from "../../global/globals";
import {PaymentMethodDto} from "../../dtos/user-account/payment-method.dto";
import {AddPaymentMethodRequest} from "../../dtos/user-account/add-payment-method.request";

export interface SetupIntentResponse {
  clientSecret: string;
}

export interface CreatePaymentMethodRequest {
  paymentRef: string;
  billingAddress: {
    line1: string;
    line2?: string | null;
    city: string;
    postalCode: string;
    country: string;
  };
}

@Injectable({providedIn: 'root'})
export class UserPaymentService {
  private readonly base = `${this.globals.backendUri}/api/account/payment-methods`;

  constructor(private http: HttpClient, private globals: Globals) {
  }

  createSetupIntent(): Observable<SetupIntentResponse> {
    return this.http.post<SetupIntentResponse>(`${this.base}/setup-intent`, {});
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
