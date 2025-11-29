import {Injectable} from '@angular/core';
import {CanActivate, Router, UrlTree} from '@angular/router';
import {Observable, of} from 'rxjs';
import {UserAuthService} from '../services/user-auth.service';

@Injectable({providedIn: 'root'})
export class UserAuthGuard implements CanActivate {
  constructor(private auth: UserAuthService, private router: Router) {
  }

  canActivate(): Observable<boolean | UrlTree> {
    // skeleton
    return of(this.auth.isAuthenticated());
  }
}
