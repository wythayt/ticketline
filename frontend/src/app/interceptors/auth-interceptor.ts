import {Injectable} from '@angular/core';
import {HttpErrorResponse, HttpEvent, HttpHandler, HttpInterceptor, HttpRequest} from '@angular/common/http';
import {AuthService} from '../services/auth.service';
import {catchError, Observable, throwError} from 'rxjs';
import {Globals} from '../global/globals';
import {NotificationService} from "../core/notification.service";
import {Router} from "@angular/router";
import {UserAuthService} from "../services/user-auth/user-auth.service";

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  private readonly loginUrl = `${this.globals.backendUri}/api/login`;

  constructor(private auth: UserAuthService,
              private globals: Globals,
              private router: Router,
              private notify: NotificationService) {
  }

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const url = req.url;
    const isPublic = url.endsWith('/api/login') || url.endsWith('/api/register');

    let request = req;
    if (!isPublic) {
      const token = this.auth.getToken();
      if (token) {
        const header = token.startsWith('Bearer ') ? token : `Bearer ${token}`;
        request = req.clone({setHeaders: {Authorization: header}});
      }
    }

    return next.handle(request).pipe(
      catchError((err: HttpErrorResponse) => {
        const status = err.status;
        const backendCode = (err.error?.code || '').toString().toLowerCase();

        if (status === 401 || backendCode.includes('unauthorized') || backendCode.includes('auth_failed')) {
          this.notify.error('Invalid email or password.');
        } else if (status === 423 || backendCode.includes('locked')) {
          this.notify.error('Your account is locked. Please contact support.');
        } else if (status === 404) {
          this.notify.error('User not found.');
        } else if (status >= 500) {
          this.notify.error('Server error. Please try again later.');
        }

        if (status === 401 && this.auth.isAuthenticated()) {
          this.auth.logout();
          this.router.navigate(['/login']);
        }

        return throwError(() => err);
      })
    );
  }
}
