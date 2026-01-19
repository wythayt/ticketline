export interface CartItemDto {
  id: number;
  merchId?: number | null;
  title: string;
  place: string | null;
  date: string | null;
  price: number;
  quantity: number;
  unavailable: boolean;
  seats?: string[];
  categories?: Record<string, number>;
  reservationUntil?: string;
  category?: string | null;
  imageId?: string | null;
  description?: string | null;
}
