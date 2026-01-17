// merch.service.ts
import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable, map} from 'rxjs';
import {environment} from '../../../environments/environment';

export type MerchTab = 'ALL' | 'MERCH' | 'REWARD';
export type PriceType = 'EUR' | 'POINTS' | string;

export interface MerchDto {
  id: number;
  title: string;
  description: string;
  price: number;
  quantity: number;
  imageId?: string | null;
  priceType: PriceType;
}

export interface CartItem {
  merchId: number;
  quantity: number;
}

@Injectable({providedIn: 'root'})
export class MerchService {
  private readonly apiBase = environment.apiBaseUrl;

  constructor(private readonly http: HttpClient) {
  }

  getMerch(): Observable<MerchDto[]> {
    return this.http.get<MerchDto[]>(`${this.apiBase}/merch`);
  }

  merchImageUrl(imageId?: string | null): string | null {
    if (!imageId) return null;

    let id = String(imageId).trim();

    if (id.startsWith('/media/')) id = id.substring('/media/'.length);
    if (id.startsWith('media/')) id = id.substring('media/'.length);

    return `/media/${encodeURIComponent(id)}`;
  }


  getPoints(): Observable<number> {
    return this.http.get<{ points: number }>(`${this.apiBase}/my-points`).pipe(
      map(r => Number(r?.points ?? 0))
    );
  }

  getCart(): Observable<CartItem[]> {
    return this.http.get<any>(`${this.apiBase}/cart`).pipe(
      map((res) => {
        const candidates = res?.merchItems ?? res?.items ?? res?.cartItems ?? [];
        if (!Array.isArray(candidates)) return [];

        return candidates
          .map((x: any) => ({
            merchId: Number(x?.merchId ?? x?.id ?? x?.merch?.id),
            quantity: Number(x?.quantity ?? x?.qty ?? 0),
          }))
          .filter((x: CartItem) => Number.isFinite(x.merchId) && x.merchId > 0 && Number.isFinite(x.quantity));
      })
    );
  }

  add(merchId: number, quantity: number): Observable<void> {
    return this.http.post<void>(`${this.apiBase}/cart/merch/items`, {merchId, quantity});
  }

  setQty(merchId: number, quantity: number): Observable<void> {
    return this.http.patch<void>(`${this.apiBase}/cart/merch/items/${merchId}`, {quantity});
  }

  remove(merchId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiBase}/cart/merch/items/${merchId}`);
  }

  isReward(item: MerchDto): boolean {
    return String(item.priceType || '').toUpperCase() === 'POINTS';
  }

  formatPrice(item: MerchDto): string {
    const isPoints = this.isReward(item);
    const val = Number(item.price ?? 0);

    if (isPoints) {
      const nice = Number.isInteger(val) ? String(val) : val.toFixed(0);
      return `${nice} P`;
    }

    const nice = Number.isInteger(val) ? `${val}` : val.toFixed(2);
    return `${nice}€`;
  }
}
