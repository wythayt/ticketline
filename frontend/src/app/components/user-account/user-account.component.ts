import {Component, OnInit} from '@angular/core';
import {MatButtonModule} from '@angular/material/button';
import {RouterLink} from '@angular/router';

import {UserAuthService} from '../../services/user-auth/user-auth.service';
import {UserAccountService} from '../../services/user-account/user-account.service';
import {AccountOverviewDto, ProfileDto} from '../../dtos/user-account/account-overview.dto';
import {PaymentMethodDto} from '../../dtos/user-account/payment-method.dto';
import {ConfirmDeleteDialogComponent} from "./edit/delete/confirm-delete-dialog.component";
import {NotificationService} from "../../core/notification.service";
import {MatDialog} from "@angular/material/dialog";

@Component({
  selector: 'app-user-account',
  templateUrl: './user-account.component.html',
  styleUrls: ['./user-account.component.scss'],
  standalone: true,
  imports: [MatButtonModule, RouterLink]
})
export class UserAccountComponent implements OnInit {
  user!: ProfileDto;
  loading = false;
  paymentMethods: PaymentMethodDto[] = [];

  constructor(
    private account: UserAccountService,
    private auth: UserAuthService,
    private notify: NotificationService,
    private dialog: MatDialog
  ) {
  }

  get greeting(): string {
    const h = new Date().getHours();
    if (h < 12) return 'Good morning';
    if (h < 18) return 'Good afternoon';
    return 'Good evening';
  }

  ngOnInit(): void {
    this.loadOverview();
  }

  private loadOverview(): void {
    this.loading = true;
    this.account.getAccountOverview().subscribe({
      next: (ov: AccountOverviewDto) => {
        this.user = ov.profile;
        this.paymentMethods = ov.paymentMethods ?? [];
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  logout(): void {
    this.auth.logout();
  }

  onDeleteAccount(): void {
    const ref = this.dialog.open(ConfirmDeleteDialogComponent, {
      width: '600px',
      autoFocus: false,
      restoreFocus: true,
      disableClose: true,
      panelClass: 'tl-dialog-surface'
    });

    ref.afterClosed().subscribe(ok => {
      if (!ok) return;

      this.account.deleteAccount().subscribe({
        next: () => {
          this.notify.success('Your account has been deleted.');
          this.auth.logout?.();
        },
        error: () => {
          this.notify.error?.('Failed to delete account. Please try again.');
        }
      });
    });
  }
}
