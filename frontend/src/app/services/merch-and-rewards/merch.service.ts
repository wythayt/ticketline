import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {delay} from 'rxjs/operators';

export type MerchTab = 'ALL' | 'MERCH' | 'REWARD';

export type MerchKind = 'MERCH' | 'REWARD';

export interface MerchItem {
  id: number;
  name: string;
  description: string;
  availability: number;
  priceEur: number;
  kind: MerchKind;
  imageUrl?: string;
}

export interface CartItem {
  merchId: number;
  quantity: number;
}

@Injectable({providedIn: 'root'})
export class MerchService {
  // Fake server state
  private readonly fakeCart: Record<number, number> = {};

  getPoints(): Observable<number> {
    return of(0).pipe(delay(120));
  }

  getMerch(): Observable<MerchItem[]> {
    const data: MerchItem[] = [
      {
        id: 1,
        name: 'Sticker Pack',
        description: 'A set of 8 premium stickers.',
        availability: 6,
        priceEur: 11,
        kind: 'MERCH'
      },
      {id: 2, name: 'Poster A2', description: 'Limited edition poster.', availability: 3, priceEur: 11, kind: 'MERCH'},
      {
        id: 3,
        name: 'Keychain',
        description: 'Metal keychain with logo.',
        availability: 10,
        priceEur: 11,
        kind: 'MERCH'
      },
      {
        id: 4,
        name: 'Reward Voucher',
        description: 'Use points to redeem.',
        availability: 99,
        priceEur: 11,
        kind: 'REWARD'
      },
      {id: 5, name: 'Cap', description: 'Adjustable size cap.', availability: 5, priceEur: 11, kind: 'MERCH'},
      {id: 6, name: 'T-Shirt', description: 'Unisex, cotton.', availability: 8, priceEur: 11, kind: 'MERCH'},
      {
        id: 7,
        name: 'Reward Upgrade',
        description: 'Extra perks (placeholder).',
        availability: 99,
        priceEur: 11,
        kind: 'REWARD'
      },
      {id: 8, name: 'Mug', description: 'Dishwasher-safe mug.', availability: 4, priceEur: 11, kind: 'MERCH'},
      {id: 9, name: 'Pins', description: 'Set of 3 enamel pins.', availability: 7, priceEur: 11, kind: 'MERCH'},
    ];
    return of(data).pipe(delay(220));
  }

  getCart(): Observable<CartItem[]> {
    const items = Object.entries(this.fakeCart).map(([id, q]) => ({merchId: Number(id), quantity: q}));
    return of(items).pipe(delay(120));
  }

  add(merchId: number, quantity: number): Observable<void> {
    this.fakeCart[merchId] = quantity;
    return of(void 0).pipe(delay(160));
  }

  setQty(merchId: number, quantity: number): Observable<void> {
    this.fakeCart[merchId] = quantity;
    return of(void 0).pipe(delay(160));
  }

  remove(merchId: number): Observable<void> {
    delete this.fakeCart[merchId];
    return of(void 0).pipe(delay(160));
  }
}
