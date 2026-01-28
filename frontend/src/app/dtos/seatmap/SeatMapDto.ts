import {SeatDto} from "./SeatDto";
import {SectorDto} from "./SectorDto";

export interface SeatMapDto {
  type: 'SEATED' | 'SECTOR' | 'STANDING';
  seats?: SeatDto[];
  sectors?: SectorDto[];
  standingAvailable?: number;
}
