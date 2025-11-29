import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {LoginRequest, LoginResponse} from '../dtos';

@Injectable({providedIn: 'root'})
export class UserAuthService {
  private readonly baseUrl = '/api';

  constructor(private http: HttpClient) {
  }

  login(req: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.baseUrl}/login`, req);
  }

  logout(): void {
    // skeleton
  }

  isAuthenticated(): boolean {
    // skeleton
    return false;
  }
}
