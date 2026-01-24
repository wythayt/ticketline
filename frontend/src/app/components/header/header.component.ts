import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { CheckoutService } from '../../services/checkout.service';
import { NotificationService } from '../../core/notification.service';

@Component({
    selector: 'app-header',
    templateUrl: './header.component.html',
    styleUrls: ['./header.component.scss'],
    standalone: false
})
export class HeaderComponent implements OnInit {

  constructor(
    public authService: AuthService,
    private checkoutService: CheckoutService,
    private router: Router,
    private notify: NotificationService
  ) { }

  ngOnInit() {
  }

  onCartClick(): void {
    if (!this.authService.isLoggedIn()) {
      this.router.navigate(['/cart']);
      return;
    }

    this.checkoutService.getOpenCartCheckoutId().subscribe({
      next: (checkoutId) => {
        if (checkoutId) {
          this.checkoutService.getCheckout(checkoutId).subscribe({
            next: (checkout) => {
              if (checkout.needsAddress && !this.checkoutService.currentShippingAddress) {
                this.router.navigate(['/checkout', checkoutId, 'address']);
                return;
              }
              this.router.navigate(['/checkout', checkoutId]);
            },
            error: () => {
              this.router.navigate(['/checkout', checkoutId]);
            }
          });
        } else {
          this.router.navigate(['/cart']);
        }
      },
      error: () => {
        this.router.navigate(['/cart']);
      }
    });
  }

  onLogoutClick(): void {
    this.authService.logoutUser();
    this.notify.info('You have been signed out.');
    this.router.navigate(['/'], {replaceUrl: true});
  }

}
