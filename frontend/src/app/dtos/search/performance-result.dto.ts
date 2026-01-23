import { VenueType } from './search.enums';

export interface PerformanceResultDto {
  performanceId: number;
  eventId: number;
  eventName: string;
  date: string; // yyyy-MM-dd
  time: string; // HH:mm

  city: string;
  venue: string;

  venueType: VenueType;
  fromPrice: number;
  availability: number;
}
