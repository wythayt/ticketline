import {Component, OnInit} from '@angular/core';
import {MatIconModule} from '@angular/material/icon';
import {MatButtonModule} from '@angular/material/button';
import {ActivatedRoute, RouterLink} from '@angular/router';
import {UserAuthService} from '../../services/user-auth/user-auth.service';
import {UserAccountService} from '../../services/user-account/user-account.service';
import {UserPaymentService} from '../../services/user-account/user-payment.service';
import {AccountOverviewDto, ProfileDto} from '../../dtos/user-account/account-overview.dto';
import {PaymentMethodDto} from '../../dtos/user-account/payment-method.dto';
import {ConfirmDeleteDialogComponent} from "./edit/delete/confirm-delete-dialog.component";
import {NotificationService} from "../../core/notification.service";
import {MatDialog} from "@angular/material/dialog";
import {CommonModule} from '@angular/common';

@Component({
  selector: 'app-user-account',
  templateUrl: './user-account.component.html',
  styleUrls: ['./user-account.component.scss'],
  standalone: true,
  imports: [MatIconModule, MatButtonModule, RouterLink, CommonModule]
})
export class UserAccountComponent implements OnInit {
  user!: ProfileDto;
  loading = false;
  methods: PaymentMethodDto[] = [];
  error: string | null = null;

  points = 0;

  constructor(
    private account: UserAccountService,
    private auth: UserAuthService,
    private payments: UserPaymentService,
    private notify: NotificationService,
    private dialog: MatDialog,
    private route: ActivatedRoute
  ) {
  }

  get greeting(): string {
    const h = new Date().getHours();
    if (h < 12) return 'Good morning';
    if (h < 18) return 'Good afternoon';
    return 'Good evening';
  }

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(p => {
      const pts = p.get('points');
      if (pts !== null) this.points = Number(pts) || 0;
    });

    this.loadOverview();
  }

  private loadOverview(): void {
    this.loading = true;
    this.account.getAccountOverview().subscribe({
      next: (ov: AccountOverviewDto) => {
        this.user = ov.profile;
        this.methods = ov.paymentMethods ?? [];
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
      panelClass: 'tl-dialog-surface',
      data: {
        title: 'Delete account',
        message: 'This will permanently delete your account and all associated data. This action cannot be undone.',
      }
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

  deletePaymentMethod(paymentRef: string): void {
    const ref = this.dialog.open(ConfirmDeleteDialogComponent, {
      width: '520px',
      autoFocus: false,
      restoreFocus: true,
      disableClose: true,
      panelClass: 'tl-dialog-surface',
      data: {
        title: 'Delete payment method',
        message: 'Are you sure you want to remove this payment method?',
      }
    });

    ref.afterClosed().subscribe(ok => {
      if (!ok) return;

      this.payments.delete(paymentRef).subscribe({
        next: () => {
          this.methods = this.methods.filter(m => m.paymentRef !== paymentRef);
          this.notify.success('Payment method removed.');
        },
        error: () => {
          this.notify.error?.('Failed to remove payment method.');
        }
      });
    });
  }
}
