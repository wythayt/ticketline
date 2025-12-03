import {Injectable} from '@angular/core';
import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import {AuthService} from '../services/auth.service';
import {Observable} from 'rxjs';
import {Globals} from '../global/globals';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {

  constructor(private authService: AuthService, private globals: Globals) {
  }

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const authUri = this.globals.backendUri + '/authentication';

    // Do not intercept authentication requests
    if (req.url === authUri) {
      return next.handle(req);
    }

    const token = this.authService.getToken();
    // If no token stored, forward the request unchanged
    if (!token) {
      return next.handle(req);
    }

    // Avoid double 'Bearer ' prefix: use token as-is if it already contains the prefix
    const headerValue = token.startsWith('Bearer ') ? token : `Bearer ${token}`;

    const authReq = req.clone({
      headers: req.headers.set('Authorization', headerValue)
    });

    return next.handle(authReq);
  }
}
