import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { UnlockRequestDto } from '../../dtos/unlock-request';
import {environment} from "../../../environments/environment";

@Injectable({ providedIn: 'root' })
export class AdminUnlockRequestService {
  private readonly apiBase = environment.apiBaseUrl;
  private readonly url = `${this.apiBase}/admin/unlock-requests`;

  constructor(private http: HttpClient) {}

  list(): Observable<UnlockRequestDto[]> {
    return this.http.get<UnlockRequestDto[]>(this.url);
  }

  getById(id: number): Observable<UnlockRequestDto> {
    return this.http.get<UnlockRequestDto>(`${this.url}/${id}`);
  }

  resolve(id: number): Observable<void> {
    return this.http.post<void>(`${this.url}/${id}/resolve`, {});
  }
}
