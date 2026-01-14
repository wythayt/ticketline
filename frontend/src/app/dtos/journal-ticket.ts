export interface JournalTicketDto {
  id: number;
  title: string;
  place: string;
  data: string;
  price: number;
  quantity: number;
  seats?: string[] | null;
  category?: string | null;
  type?: string | null;
}
