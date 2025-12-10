import {Component} from '@angular/core';
import {UserAuthService} from '../../services/user-auth/user-auth.service';
import {ProfileDto} from "../../dtos/user-account/profile.dto";
import {PaymentMethodDto} from "../../dtos/user-account/payment-method.dto";
import {UserAccountService} from "../../services/user-account/user-account.service";
import {UserPaymentService} from "../../services/user-account/user-payment.service";

@Component({
  selector: 'app-user-account',
  templateUrl: './user-account.component.html',
  styleUrls: ['./user-account.component.scss']
})
export class UserAccountComponent {
  user!: ProfileDto;
  editing = false;
  loading = false;

  paymentMethods: PaymentMethodDto[] = [];
  loadingPayments = false;

  constructor(
    private account: UserAccountService,
    private payments: UserPaymentService,
    private auth: UserAuthService
  ) {
  }

  load(): void {
    this.loading = true;
    this.account.getProfile().subscribe({
      next: p => {
        this.user = p;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  deleteAccount(): void {
    this.account.deleteAccount().subscribe();
  }

  logout(): void {
    this.auth.logout();
  }

  loadPayments(): void {
    this.loadingPayments = true;
    this.payments.list().subscribe({
      next: items => {
        this.paymentMethods = items;
        this.loadingPayments = false;
      },
      error: () => {
        this.loadingPayments = false;
      }
    });
  }

  removePayment(paymentRef: string): void {
    this.payments.delete(paymentRef).subscribe({
      next: () => this.loadPayments()
    });
  }

  openAddPaymentForm(): void {
  }
}
