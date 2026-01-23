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

    // If already authenticated:
    // 1) If admin, keep them in admin area
    // 2) Otherwise go to returnUrl or /account
    const returnUrl = route.queryParams['returnUrl'] || '/account';
    if (this.auth.isAdmin()) {
      const adminTarget = typeof returnUrl === 'string' && returnUrl.startsWith('/admin')
        ? returnUrl
        : '/admin';
      return this.router.createUrlTree([adminTarget]);
    }
    return this.router.createUrlTree([returnUrl]);
  }
}
