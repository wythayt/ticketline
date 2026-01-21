import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AdminUserSearchResult } from '../../dtos/admin/user-search-result';

export interface AdminUserSearchParams {
  emailLike?: string;
  role?: string;
  status?: string;
  showAll?: boolean;
  page?: number;
  size?: number;
}

@Injectable({ providedIn: 'root' })
export class AdminUserSearchService {
  private readonly apiBase = environment.apiBaseUrl;
  private readonly url = `${this.apiBase}/admin/users`;

  constructor(private http: HttpClient) {}

  search(params: AdminUserSearchParams): Observable<AdminUserSearchResult[]> {
    let httpParams = new HttpParams();

    if (params.emailLike) {
      httpParams = httpParams.set('emailLike', params.emailLike);
    }
    if (params.role) {
      httpParams = httpParams.set('role', params.role);
    }
    if (params.status) {
      httpParams = httpParams.set('status', params.status);
    }
    if (params.showAll) {
      httpParams = httpParams.set('showAll', 'true');
    }
    if (params.page !== undefined) {
      httpParams = httpParams.set('page', String(params.page));
    }
    if (params.size !== undefined) {
      httpParams = httpParams.set('size', String(params.size));
    }

    return this.http.get<AdminUserSearchResult[]>(this.url, { params: httpParams });
  }

  lockUser(id: number): Observable<void> {
    return this.http.post<void>(`${this.url}/${id}/lock`, {});
  }

  unlockUser(id: number): Observable<void> {
    return this.http.post<void>(`${this.url}/${id}/unlock`, {});
  }

  resetPassword(id: number): Observable<void> {
    return this.http.post<void>(`${this.url}/${id}/password-reset`, {});
  }
}
