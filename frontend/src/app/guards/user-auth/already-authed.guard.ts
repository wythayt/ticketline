import {Injectable} from '@angular/core';
import {ActivatedRouteSnapshot, CanActivate, Router, UrlTree} from '@angular/router';
import {UserAuthService} from '../../services/user-auth/user-auth.service';

@Injectable({providedIn: 'root'})
export class AlreadyAuthedGuard implements CanActivate {
  constructor(private auth: UserAuthService, private router: Router) {
  }

  canActivate(route: ActivatedRouteSnapshot): boolean | UrlTree {
    // If NOT authenticated, allow access to /login or /register
    if (!this.auth.isAuthenticated()) return true;

    // If already authenticated, bounce to returnUrl or /account
    const ret = route.queryParams['returnUrl'] || '/account';
    return this.router.createUrlTree([ret]);
  }
}
