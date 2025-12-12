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
    const isPublic = url.endsWith('/api/login') || url.endsWith('/api/register');

    let request = req;
    const token = this.auth.getToken();

    if (!isPublic && token) {
      const header = token.startsWith('Bearer ') ? token : `Bearer ${token}`;
      request = req.clone({setHeaders: {Authorization: header}});
    }

    return next.handle(request).pipe(
      catchError((err: HttpErrorResponse) => {
        const status = err.status;

        if (status === 401) {
          this.notify.error('Invalid or expired session. Please log in again.');
          const returnUrl = this.router.url || '/account';
          this.auth.logout(); // clear token and subjects
          this.router.navigate(['/login'], {queryParams: {returnUrl}});
        } else if (status === 403) {
          this.notify.error('Forbidden. You do not have access.');
        } else if (status >= 500) {
          this.notify.error('Server error. Please try again later.');
        }

        return throwError(() => err);
      })
    );
  }
}
