import {Injectable} from '@angular/core';
import {MatSnackBar} from '@angular/material/snack-bar';

@Injectable({providedIn: 'root'})
export class NotificationService {
  constructor(private snack: MatSnackBar) {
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
}
