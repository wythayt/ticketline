import {Injectable} from '@angular/core';
import {CanActivate, Router, UrlTree} from '@angular/router';
import {UserAuthService} from '../../services/user-auth/user-auth.service';

@Injectable({providedIn: 'root'})
export class UserAuthGuard implements CanActivate {
  constructor(private auth: UserAuthService, private router: Router) {
  }

  canActivate(): boolean | UrlTree {
    return this.auth.isAuthenticated() ? true : this.router.parseUrl('/login');
  }
}
