import {UserAuthService} from "../../services/user-auth/user-auth.service";
import {NotificationService} from "../../core/notification.service";
import {HttpErrorResponse, HttpEvent, HttpHandler, HttpInterceptor, HttpRequest} from "@angular/common/http";
import {Router} from "@angular/router";
import {Injectable} from "@angular/core";
import {catchError, Observable, throwError} from "rxjs";

@Injectable()
export class UserAuthInterceptor implements HttpInterceptor {
  constructor(
    private auth: UserAuthService,
    private notify: NotificationService,
    private router: Router
  ) {
  }

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const url = req.url;
    const isAuthEndpoint = /\/api\/(login|register|logout)\b/.test(url);
    const isPreflight = req.method === 'OPTIONS';

    let request = req;
    const token = this.auth.getToken();
    if (!isAuthEndpoint && !isPreflight && token) {
      const header = token.startsWith('Bearer ') ? token : `Bearer ${token}`;
      request = req.clone({setHeaders: {Authorization: header}});
    }

    return next.handle(request).pipe(
      catchError((err: HttpErrorResponse) => {
        if (isAuthEndpoint || isPreflight) {
          return throwError(() => err);
        }

        if (err.status === 401) {
          this.notify.error('Your session expired. Please sign in again.');
          const returnUrl = this.router.url || '/account';
          this.auth.logout();
          this.router.navigate(['/login'], {queryParams: {returnUrl}});
        } else if (err.status === 403) {
          this.notify.error('Forbidden. You do not have access.');
        } else if (err.status >= 500) {
          this.notify.error('Server error. Please try again later.');
        }

        return throwError(() => err);
      })
    );
  }
}
