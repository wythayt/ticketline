import {EventDto} from "./event";

export interface PerformanceDto {
  id: number;
  date: string;
  time: string;
  location: string;
}

export interface EventPerformances extends EventDto {
  performances: PerformanceDto[];
}
