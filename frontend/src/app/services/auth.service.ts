import {Injectable} from '@angular/core';
import {AuthRequest} from '../dtos/auth-request';
import {Observable} from 'rxjs';
import { HttpClient } from '@angular/common/http';
import {tap} from 'rxjs/operators';
import {jwtDecode} from 'jwt-decode';
import {Globals} from '../global/globals';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private authBaseUri: string = this.globals.backendUri + '/authentication';

  constructor(private httpClient: HttpClient, private globals: Globals) {
  }

  /**
   * Login in the user. If it was successful, a valid JWT token will be stored
   *
   * @param authRequest User data
   */
  loginUser(authRequest: AuthRequest): Observable<string> {
    return this.httpClient.post(this.authBaseUri, authRequest, {responseType: 'text'})
      .pipe(
        tap((authResponse: string) => this.setToken(authResponse))
      );
  }


  /**
   * Check if a valid JWT token is saved in the localStorage
   */
  isLoggedIn() {
    const token = this.getToken();
    if (!token) return false;
    const expiration = this.getTokenExpirationDate(token);
    if (!expiration) return true;
    const isValid = expiration.valueOf() > new Date().valueOf();
    if (!isValid) {
      localStorage.removeItem('authToken');
      localStorage.removeItem('auth.token');
      localStorage.removeItem('roles');
    }
    return isValid;
  }

  logoutUser() {
    console.log('Logout');
    localStorage.removeItem('authToken');
    localStorage.removeItem('auth.token');
    localStorage.removeItem('roles');
  }

  getToken() {
    return localStorage.getItem('auth.token') ?? localStorage.getItem('authToken');
  }

  /**
   * Returns the user role based on the current token
   */
  getUserRole() {
    const token = this.getToken();
    if (!token) return 'UNDEFINED';
    const decoded: any = jwtDecode(token);
    const roles: string[] = decoded?.rol ?? decoded?.roles ?? [];
    if (roles.includes('ADMIN') || roles.includes('ROLE_ADMIN')) {
      return 'ADMIN';
    }
    if (roles.includes('USER') || roles.includes('ROLE_USER')) {
      return 'USER';
    }
    return 'UNDEFINED';
  }


  private setToken(authResponse: string) {
    localStorage.setItem('authToken', authResponse);
  }

  private getTokenExpirationDate(token: string): Date {

    const decoded: any = jwtDecode(token);
    if (decoded.exp === undefined) {
      return null;
    }

    const date = new Date(0);
    date.setUTCSeconds(decoded.exp);
    return date;
  }

}
