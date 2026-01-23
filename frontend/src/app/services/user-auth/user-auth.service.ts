import {Injectable} from "@angular/core";
import {HttpClient} from "@angular/common/http";
import {Router} from "@angular/router";
import {NotificationService} from "../../core/notification.service";
import {Globals} from "../../global/globals";
import {LoginRequest, LoginResponse} from "../../components/user-auth";
import {Observable} from "rxjs";
import {tap} from "rxjs/operators";
import {environment} from "../../../environments/environment";
import {ResetPasswordResponseDto} from "../../dtos/auth/reset-password-response.dto";
import {ResetPasswordRequestDto} from "../../dtos/auth/reset-password-request.dto";
import {ForgotPasswordResponseDto} from "../../dtos/auth/forgot-password-response.dto";
import {ForgotPasswordRequestDto} from "../../dtos/auth/forgot-password-request.dto";
import {ResetTokenRemainingResponseDto} from "../../dtos/auth/reset-token-remaining.dto";

@Injectable({providedIn: 'root'})
export class UserAuthService {
  private readonly apiBase = environment.apiBaseUrl;
  private readonly loginUrl = `${this.apiBase}/login`;
  private readonly TOKEN_KEY = 'auth.token';
  private readonly ROLES_KEY = 'roles';

  constructor(
    private http: HttpClient,
    private router: Router,
    private notify: NotificationService,
    private globals: Globals
  ) {
  }

  login(req: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(this.loginUrl, req).pipe(
      tap(res => {
        this.setToken(res.token); // token already "Bearer <jwt>"
        this.setRoles(res.roles);
      })
    );
  }

  logout(): void {
    this.http.post<void>(`${this.apiBase}/logout`, {}, {observe: 'response'})
      .subscribe({
        next: () => {
        }, error: () => {
        }
      });
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem('authToken');
    localStorage.removeItem(this.ROLES_KEY);
    this.router.navigate(['/'], {replaceUrl: true});
    this.notify.info('You have been signed out.');
  }

  isAuthenticated(): boolean {
    const token = this.getToken();
    if (!token) {
      return false;
    }
    const raw = token.startsWith('Bearer ') ? token.slice(7) : token;
    const payload = this.decodeJwt(raw);
    if (!payload?.exp) {
      return true;
    }
    const isValid = payload.exp > Math.floor(Date.now() / 1000);
    if (!isValid) {
      localStorage.removeItem(this.TOKEN_KEY);
      localStorage.removeItem('authToken');
      localStorage.removeItem(this.ROLES_KEY);
    }
    return isValid;
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY) ?? localStorage.getItem('authToken');
  }

  setToken(token: string) {
    const raw =
      token.startsWith('Bearer ')
        ? token.substring('Bearer '.length)
        : token;

    localStorage.setItem(this.TOKEN_KEY, raw);
    localStorage.setItem('authToken', raw);
  }

  setRoles(roles: string[]): void {
    localStorage.setItem(this.ROLES_KEY, JSON.stringify(roles));
  }

  getRoles(): string[] {
    const token = this.getToken();
    if (token) {
      const raw = token.startsWith('Bearer ') ? token.slice(7) : token;
      const payload = this.decodeJwt(raw);
      if (payload) {
        const roles = payload.roles ?? payload.rol;
        if (Array.isArray(roles)) {
          return roles;
        }
      }
    }
    const raw = localStorage.getItem(this.ROLES_KEY);
    return raw ? JSON.parse(raw) : [];
  }

  isAdmin(): boolean {
    const roles = this.getRoles();
    return roles.includes('ADMIN') || roles.includes('ROLE_ADMIN');
  }

  private decodeJwt(rawJwt: string): any | null {
    try {
      const payload = rawJwt.split('.')[1];
      return JSON.parse(atob(payload));
    } catch {
      return null;
    }
  }

  forgotPassword(
    req: ForgotPasswordRequestDto
  ): Observable<ForgotPasswordResponseDto> {
    return this.http.post<ForgotPasswordResponseDto>(
      `${this.apiBase}/forgot-password`,
      req
    );
  }

  resetPassword(
    req: ResetPasswordRequestDto
  ): Observable<ResetPasswordResponseDto> {
    return this.http.post<ResetPasswordResponseDto>(
      `${this.apiBase}/reset-password`,
      req
    );
  }

  onForgotPasswordClick(): void {
    this.router.navigate(['/forgot-password']);
  }

  getResetTokenRemaining(
    token: string
  ): Observable<ResetTokenRemainingResponseDto> {
    return this.http.get<ResetTokenRemainingResponseDto>(
      `${this.apiBase}/reset-password/remaining`,
      { params: { token } }
    );
  }

  getEmail(): string | null {
    const token = this.getToken();
    if (!token) return null;

    const payload = this.decodeJwt(token);
    return payload?.sub ?? null;
  }
}
