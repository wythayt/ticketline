import {Injectable} from "@angular/core";
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {SeatMapDto} from "../dtos/seatmap/SeatMapDto";
import {environment} from "../../environments/environment";


@Injectable({ providedIn: 'root' })
export class SeatmapService {
  private baseUrl = `${environment.apiBaseUrl}/seatmap`;

  constructor(private http: HttpClient) {}

  getSeatmap(performanceId: number): Observable<SeatMapDto> {
    return this.http.get<SeatMapDto>(`${this.baseUrl}?performanceId=${performanceId}`);
  }


  reserveSeat(userId: number, performanceId: number, seatId: number): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/reserve-seat`, {
      userId,
      performanceId,
      seatId
    });
  }


  buySeat(userId: number, performanceId: number, seatId: number): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/buy-seat`, {
      userId,
      performanceId,
      seatId
    });
  }

  // ---- SECTOR: reserve quantity ----
  reserveSector(
    userId: number,
    performanceId: number,
    sectorId: number,
    quantity: number
  ): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/reserve-sector`, {
      userId,
      performanceId,
      sectorId,
      quantity
    });
  }

  // ---- SECTOR: buy quantity ----
  buySector(
    userId: number,
    performanceId: number,
    sectorId: number,
    quantity: number
  ): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/buy-sector`, {
      userId,
      performanceId,
      sectorId,
      quantity
    });
  }

  // ---- STANDING: buy quantity ----
  buyStanding(
    userId: number,
    performanceId: number,
    quantity: number
  ): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/buy-standing`, {
      userId,
      performanceId,
      quantity
    });
  }
}
