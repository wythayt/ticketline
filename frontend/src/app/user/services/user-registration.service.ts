import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {RegistrationRequest, RegistrationResponse} from '../dtos';

@Injectable({providedIn: 'root'})
export class UserRegistrationService {
  private readonly baseUrl = '/api';

  constructor(private http: HttpClient) {
  }

  register(req: RegistrationRequest): Observable<RegistrationResponse> {
    return this.http.post<RegistrationResponse>(`${this.baseUrl}/register`, req);
  }
}
