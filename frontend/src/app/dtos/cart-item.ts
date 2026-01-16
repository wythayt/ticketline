export interface CartItemDto {
  id: number;
  title: string;
  place: string;
  date: string;
  price: number;
  quantity: number;
  unavailable: boolean;
  seats?: string[];
  categories?: Record<string, number>;
  reservationUntil?: string;
}
