// DTO used on the frontend to collect all data for creating a performance.
// It is later split into multiple backend calls (performance + venue).

export type VenueType = 'STANDING' | 'SEATED' | 'SECTOR';

export interface CreatePerformanceRequest {
  // PerformanceCreationDto fields
  eventId: number;
  titel: string;   // must be "titel" to match backend PerformanceCreationDto
  date: string;    // ISO date: yyyy-MM-dd
  time: string;    // HH:mm
  city: string;
  venue: string;

  // Selected venue type (maps to backend VenueType enum)
  venueType: VenueType;

  // Standing venue data
  standingCapacity?: number;
  standingPrice?: number;

  // Seated venue data (exactly 5 row prices)
  seatedPrices?: number[];

  // Sector venue data (12 sectors A–L)
  sectorCapacities?: number[];
  sectorPrices?: number[];
}
