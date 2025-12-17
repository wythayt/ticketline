import {Injectable} from '@angular/core';
import {ActivatedRouteSnapshot, CanActivate, Router, RouterStateSnapshot, UrlTree} from '@angular/router';
import {UserAuthService} from '../../services/user-auth/user-auth.service';

@Injectable({providedIn: 'root'})
export class UserAuthGuard implements CanActivate {
  constructor(private auth: UserAuthService, private router: Router) {
  }

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean | UrlTree {
    if (this.auth.isAuthenticated()) return true;

    // send to /login and remember where user wanted to go
    return this.router.createUrlTree(['/login'], {
      queryParams: {returnUrl: state.url}
    });
  }

  canActivateChild(childRoute: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean | UrlTree {
    return this.canActivate(childRoute, state);
  }
}
