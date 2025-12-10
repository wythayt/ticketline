import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {Globals} from "../../global/globals";
import {ProfileDto} from "../../dtos/user-account/profile.dto";
import {UpdateProfileRequest} from "../../dtos/user-account/update-profile.request";
import {ChangePasswordRequest} from "../../dtos/user-account/change-password.request";

@Injectable({providedIn: 'root'})
export class UserAccountService {
  private readonly base = `${this.globals.backendUri}/api/account`;

  constructor(private http: HttpClient, private globals: Globals) {
  }

  getProfile(): Observable<ProfileDto> {
    return this.http.get<ProfileDto>(`${this.base}/profile`);
  }

  updateProfile(req: UpdateProfileRequest): Observable<ProfileDto> {
    return this.http.put<ProfileDto>(`${this.base}/profile`, req);
  }

  changePassword(req: ChangePasswordRequest): Observable<void> {
    return this.http.post<void>(`${this.base}/password`, req);
  }

  deleteAccount(): Observable<void> {
    return this.http.delete<void>(`${this.base}`);
  }
}
