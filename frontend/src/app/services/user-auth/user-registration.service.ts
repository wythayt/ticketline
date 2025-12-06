import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {Globals} from "../../global/globals";
import {RegistrationRequest, RegistrationResponse} from '../../components/user-auth';

@Injectable({providedIn: 'root'})
export class UserRegistrationService {
  private readonly baseUrl  = `${this.globals.backendUri}/api`;
  private readonly registrationUrl = `${this.baseUrl}/register`;

  constructor(
    private http: HttpClient,
    private globals: Globals) {
  }

  register(req: RegistrationRequest): Observable<RegistrationResponse> {
    return this.http.post<RegistrationResponse>(this.registrationUrl, req);
  }
}
