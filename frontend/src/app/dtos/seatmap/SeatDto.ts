export interface SeatDto {
  id: number;
  row: number;
  number: number;
  price: number;
  booked: boolean;
  category: string;   // A, B, C
}
