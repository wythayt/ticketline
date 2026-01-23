import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { UnlockRequestDto } from '../../dtos/unlock-request';
import {environment} from "../../../environments/environment";

@Injectable({ providedIn: 'root' })
export class AdminUnlockRequestService {
  private readonly apiBase = environment.apiBaseUrl;
  private readonly url = `${this.apiBase}/admin/unlock-requests`;

  constructor(private http: HttpClient) {}

  list(
    page: number,
    size: number,
    status?: 'OPEN' | 'RESOLVED',
    resolvedBy?: string,
    sort?: 'NEWEST' | 'OLDEST'
  ): Observable<HttpResponse<UnlockRequestDto[]>> {
    let params = new HttpParams()
      .set('page', String(page))
      .set('size', String(size));

    if (status) {
      params = params.set('status', status);
    }
    if (resolvedBy) {
      params = params.set('resolvedBy', resolvedBy);
    }
    if (sort) {
      params = params.set('sort', sort);
    }

    return this.http.get<UnlockRequestDto[]>(this.url, { params, observe: 'response' });
  }

  getById(id: number): Observable<UnlockRequestDto> {
    return this.http.get<UnlockRequestDto>(`${this.url}/${id}`);
  }

  resolve(id: number): Observable<void> {
    return this.http.post<void>(`${this.url}/${id}/resolve`, {});
  }
}
