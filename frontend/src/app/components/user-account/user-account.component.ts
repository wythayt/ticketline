import {Component, OnInit} from '@angular/core';
import {MatButtonModule} from '@angular/material/button';
import {RouterLink} from '@angular/router';

import {UserAuthService} from '../../services/user-auth/user-auth.service';
import {UserAccountService} from '../../services/user-account/user-account.service';
import {ProfileDto} from '../../dtos/user-account/profile.dto';
import {PaymentMethodDto} from '../../dtos/user-account/payment-method.dto';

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
    private auth: UserAuthService
  ) {
  }

  get greeting(): string {
    const h = new Date().getHours();
    if (h < 12) return 'Good morning';
    if (h < 18) return 'Good afternoon';
    return 'Good evening';
  }

  ngOnInit(): void {
    this.loadProfile();
  }

  private loadProfile(): void {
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
    console.warn('Delete Account clicked (design only)');
  }

  logout(): void {
    this.auth.logout();
  }
}
