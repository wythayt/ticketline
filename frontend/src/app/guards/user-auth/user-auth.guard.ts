import {Injectable} from '@angular/core';
import {ActivatedRouteSnapshot, CanActivate, Router, RouterStateSnapshot, UrlTree} from '@angular/router';
import {UserAuthService} from '../../services/user-auth/user-auth.service';
import {AuthService} from '../../services/auth.service';

@Injectable({providedIn: 'root'})
export class UserAuthGuard implements CanActivate {
  constructor(
    private auth: UserAuthService,
    private legacyAuth: AuthService,
    private router: Router
  ) {
  }

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean | UrlTree {
    const token = this.auth.getToken();
    if (token && !this.auth.isAuthenticated()) {
      return this.router.createUrlTree(['/']);
    }
    if (token) {
      const roles = this.auth.getRoles();
      if (roles.includes('ADMIN') || roles.includes('ROLE_ADMIN')) {
        return this.router.createUrlTree(['/admin']);
      }
      return true;
    }

    if (this.legacyAuth.isLoggedIn() && this.legacyAuth.getUserRole() === 'USER') {
      const legacyToken = this.legacyAuth.getToken();
      if (legacyToken) {
        this.auth.setToken(legacyToken);
      }
      return true;
    }

    // send to /login and remember where user wanted to go
    return this.router.createUrlTree(['/login'], {
      queryParams: {returnUrl: state.url}
    });
  }

  canActivateChild(childRoute: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean | UrlTree {
    return this.canActivate(childRoute, state);
  }
}
