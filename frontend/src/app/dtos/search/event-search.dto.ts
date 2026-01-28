import { EventCategory } from './search.enums';

export interface EventSearchDto {
  name?: string;
  category?: EventCategory;
  durationMinutes?: number;
  durationToleranceMinutes?: number;
  keyword?: string;
  query?: string;
}
