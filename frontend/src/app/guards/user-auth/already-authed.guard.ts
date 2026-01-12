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

    // If the user is already authenticated:
    // 1) If the login was attempted due to a guard redirect,
    //    then forward to the originally intended URL
    // 2) Otherwise redirect to /news (default landing page after login)
    const returnUrl = route.queryParams['returnUrl'] || '/news';
    return this.router.createUrlTree([returnUrl]);
  }
}
