import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { CheckoutDto } from '../dtos/checkout';
import { Globals } from '../global/globals';
import { PaymentMethodDto } from '../dtos/user-account/payment-method.dto';
import { AddPaymentMethodRequest } from '../dtos/user-account/add-payment-method.request';
import { AddManualPaymentMethodRequest } from '../dtos/user-account/add-manual-payment-method.request';

export type AddressPayload = {
  fullName?: string;
  phone?: string;
  line1?: string;
  line2?: string;
  city?: string;
  state?: string;
  postalCode?: string;
  country?: string;
};

export type PayRequest = {
  receiptEmail?: string;
  address?: AddressPayload;
};

@Injectable({
  providedIn: 'root'
})
export class CheckoutService {

  private readonly baseUrl = '/api/checkout';
  private readonly paymentsUrl = `${this.globals.backendUri}/api/account/payments`;
  private readonly checkoutSubject = new BehaviorSubject<CheckoutDto | null>(null);
  private readonly checkoutIdSubject = new BehaviorSubject<number | null>(null);
  private checkoutAddress: AddressPayload | null = null;

  readonly checkout$ = this.checkoutSubject.asObservable();
  readonly checkoutId$ = this.checkoutIdSubject.asObservable();

  constructor(private http: HttpClient, private globals: Globals) {}

  startCheckout(): Observable<number> {
    return this.http.post<number>(this.baseUrl, {});
  }

  getOpenCartCheckoutId(): Observable<number | null> {
    return this.http.get<number | null>(`${this.baseUrl}/open/cart`);
  }

  getCheckout(checkoutId: number): Observable<CheckoutDto> {
    return this.http.get<CheckoutDto>(`${this.baseUrl}/${checkoutId}`);
  }

  pay(checkoutId: number, payload?: PayRequest): Observable<void> {
    const address = this.checkoutAddress && this.hasAddressValue(this.checkoutAddress)
      ? this.checkoutAddress
      : undefined;
    const mergedPayload = {
      ...(payload ?? {}),
      ...(address ? {address} : {})
    };

    return this.http.post<void>(
      `${this.baseUrl}/${checkoutId}/pay`,
      mergedPayload
    );
  }

  cancel(checkoutId: number): Observable<void> {
    return this.http.post<void>(
      `${this.baseUrl}/${checkoutId}/cancel`,
      {}
    );
  }

  listPaymentMethods(): Observable<PaymentMethodDto[]> {
    return this.http.get<PaymentMethodDto[]>(`${this.paymentsUrl}`);
  }

  addPaymentMethod(req: AddPaymentMethodRequest): Observable<PaymentMethodDto> {
    return this.http.post<PaymentMethodDto>(`${this.paymentsUrl}`, req);
  }

  addManualPaymentMethod(req: AddManualPaymentMethodRequest): Observable<PaymentMethodDto> {
    return this.http.post<PaymentMethodDto>(`${this.paymentsUrl}/manual`, req);
  }

  setCheckout(checkout: CheckoutDto | null): void {
    this.checkoutSubject.next(checkout);
  }

  setCheckoutId(checkoutId: number | null): void {
    if (checkoutId !== this.checkoutIdSubject.value) {
      this.checkoutAddress = null;
    }
    this.checkoutIdSubject.next(checkoutId);
  }

  setCheckoutAddress(address: AddressPayload): void {
    this.checkoutAddress = address;
  }

  clearCheckoutAddress(): void {
    this.checkoutAddress = null;
  }

  private hasAddressValue(address: AddressPayload): boolean {
    return Object.values(address).some(v => Boolean((v ?? '').toString().trim()));
  }

  get currentCheckout(): CheckoutDto | null {
    return this.checkoutSubject.value;
  }

  get currentCheckoutId(): number | null {
    return this.checkoutIdSubject.value;
  }
}
