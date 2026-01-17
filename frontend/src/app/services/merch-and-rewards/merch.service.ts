import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable, map} from 'rxjs';
import {environment} from "../../../environments/environment";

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
  cartItemId: number;
  merchId: number;
  quantity: number;
}

@Injectable({providedIn: 'root'})
export class MerchService {

  private readonly api = environment.apiBaseUrl;

  private readonly merchBase = `${this.api}/merch`;
  private readonly cartBase = `${this.api}/cart`;
  private readonly pointsUrl = `${this.api}/my-points`;
  private readonly mediaBase = `${this.api.replace(/\/api$/, '')}/media`;

  constructor(private readonly http: HttpClient) {
  }

  getMerch(): Observable<MerchDto[]> {
    return this.http.get<MerchDto[]>(this.merchBase);
  }

  getPoints(): Observable<number> {
    return this.http.get<any>(this.pointsUrl).pipe(
      map(r => Number(r?.points ?? r ?? 0))
    );
  }

  getCart(): Observable<CartItem[]> {
    return this.http.get<any>(this.cartBase).pipe(
      map((res) => {
        const arr = Array.isArray(res) ? res : (res?.items ?? res?.cartItems ?? []);
        if (!Array.isArray(arr)) return [];

        return arr
          .map((x: any) => ({
            cartItemId: Number(x?.cartItemId ?? x?.id ?? x?.cartItem?.id),
            merchId: Number(x?.merchId ?? x?.merch?.merchId ?? x?.merch?.id),
            quantity: Number(x?.quantity ?? x?.qty ?? 0),
          }))
          .filter((x: CartItem) =>
            Number.isFinite(x.cartItemId) && x.cartItemId > 0 &&
            Number.isFinite(x.merchId) && x.merchId > 0 &&
            Number.isFinite(x.quantity) && x.quantity >= 0
          );
      })
    );
  }

  add(merchId: number, quantity: number): Observable<void> {
    return this.http.post<void>(
      `${this.cartBase}/addMerch`,
      null,
      {params: {merchId: String(merchId), quantity: String(quantity)}}
    );
  }

  setQty(merchId: number, quantity: number): Observable<void> {
    return this.http.post<void>(
      `${this.cartBase}/changeMerch`,
      null,
      {params: {merchId: String(merchId), quantity: String(quantity)}}
    );
  }

  remove(cartItemId: number): Observable<void> {
    return this.http.post<void>(
      `${this.cartBase}/delete`,
      null,
      {params: {cartItemId: String(cartItemId)}}
    );
  }

  merchImageUrl(imageId?: string | null): string | null {
    if (!imageId) return null;

    let id = String(imageId).trim();
    if (id.startsWith('/media/')) id = id.substring('/media/'.length);
    if (id.startsWith('media/')) id = id.substring('media/'.length);

    // ✅ IMPORTANT: if apiBaseUrl is absolute, images must also be absolute
    return `${this.mediaBase}/${encodeURIComponent(id)}`;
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
