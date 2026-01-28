export interface PerformanceSearchDto {
  eventName?: string;
  city?: string;
  venue?: string;

  date?: string; // yyyy-MM-dd
  dateToleranceDays?: number;

  time?: string; // HH:mm
  timeToleranceMinutes?: number;

  query?: string;

  minPrice?: number;
  maxPrice?: number;
}
