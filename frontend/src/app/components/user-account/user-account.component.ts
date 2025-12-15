import {Component, OnInit} from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import {MatButtonModule} from '@angular/material/button';
import {RouterLink} from '@angular/router';

import {UserAuthService} from '../../services/user-auth/user-auth.service';
import {UserAccountService} from '../../services/user-account/user-account.service';
import {UserPaymentService} from '../../services/user-account/user-payment.service';
import {AccountOverviewDto, ProfileDto} from '../../dtos/user-account/account-overview.dto';
import {PaymentMethodDto} from '../../dtos/user-account/payment-method.dto';
import { CommonModule } from '@angular/common';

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

  constructor(
    private account: UserAccountService,
    private auth: UserAuthService,
    private payments: UserPaymentService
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
        this.methods = ov.paymentMethods ?? [];
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  deleteAccount(): void {
    console.warn('Delete Account clicked (design only)');
  }

  logout(): void {
    this.auth.logout();
  }

  deletePaymentMethod(paymentRef: string): void {
    if (!confirm('Remove this payment method?')) return;

    this.payments.delete(paymentRef).subscribe({
      next: () => {
        // обновляем локальный список
        this.methods = this.methods.filter(m => m.paymentRef !== paymentRef);
      },
      error: () => {
        this.error = 'Failed to delete payment method';
      }
    });
  }
}
