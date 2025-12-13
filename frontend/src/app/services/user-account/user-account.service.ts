import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {map, Observable} from 'rxjs';
import {Globals} from "../../global/globals";
import {AccountOverviewDto, ProfileDto} from "../../dtos/user-account/account-overview.dto";
import {UpdateProfileRequest} from "../../dtos/user-account/update-profile.request";
import {ChangePasswordRequest} from "../../dtos/user-account/change-password.request";
import {tap} from "rxjs/operators";
import {UserAuthService} from "../user-auth/user-auth.service";

@Injectable({providedIn: 'root'})
export class UserAccountService {
  private readonly base = `${this.globals.backendUri}/api/account`;

  constructor(private http: HttpClient,
              private globals: Globals,
              private auth: UserAuthService) {
  }

  getAccountOverview(): Observable<AccountOverviewDto> {
    return this.http.get<AccountOverviewDto>(`${this.base}`);
  }

  updateProfile(req: UpdateProfileRequest) {
    return this.http.put<ProfileDto>(
      `${this.base}/edit`,
      req,
      {observe: 'response'}
    ).pipe(
      tap(res => {
        const auth = res.headers.get('Authorization');
        if (auth && auth.startsWith('Bearer ')) {
          this.auth.setToken(auth);
        }
      }),
      map(res => res.body as ProfileDto)
    );
  }


  changePassword(req: ChangePasswordRequest): Observable<void> {
    return this.http.post<void>(`${this.base}/edit`, req);
  }

  deleteAccount(): Observable<void> {
    return this.http.delete<void>(`${this.base}`);
  }
}
