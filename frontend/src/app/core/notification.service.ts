import {Injectable} from '@angular/core';
import {MatSnackBar} from '@angular/material/snack-bar';
import {Router} from '@angular/router';

@Injectable({providedIn: 'root'})
export class NotificationService {
  constructor(private snack: MatSnackBar, private router: Router) {
  }

  success(msg: string): void {
    this.snack.open(msg, 'OK', {duration: 2500, panelClass: ['snack-success']});
  }

  error(msg: string): void {
    this.snack.open(msg, 'Dismiss', {duration: 4000, panelClass: ['snack-error']});
  }

  info(msg: string): void {
    this.snack.open(msg, 'OK', {duration: 3000});
  }

  accountLocked(): void {
    const ref = this.snack.open(
      'Your account is locked.',
      'Request unlock',
      {
        duration: 6000,
        panelClass: ['snack-error']
      }
    );

    ref.onAction().subscribe(() => {
      this.router.navigate(['/unlock-request']);
    });
  }

  loginToPurchase(): void {
    const ref = this.snack.open(
      'You need to log in to purchase tickets.',
      'Log in',
      {
        duration: 6000,
        panelClass: ['snack-info']
      }
    );

    ref.onAction().subscribe(() => {
      this.router.navigate(['/login'], {
        queryParams: {returnUrl: this.router.url}
      });
    });
  }
}
