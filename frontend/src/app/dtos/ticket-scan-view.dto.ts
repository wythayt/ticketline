export interface TicketScanViewDto {
  ticketNumber: string;
  eventTitle: string;
  date: string;
  time: string;
  venue: string;
  city?: string;
  venueType?: string; // "SEATED" | "SECTOR" | "STANDING"
  place: string;
}
