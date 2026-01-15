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
    // 1) If a returnUrl is present (guard redirect), go there
    // 2) Otherwise go to /account (account settings)
    const returnUrl = route.queryParams['returnUrl'] || '/account';
    return this.router.createUrlTree([returnUrl]);
  }
}
