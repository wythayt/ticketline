import { Component, OnDestroy, OnInit } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { filter, Subscription } from 'rxjs';
import { AuthService } from '../../services/auth.service';
import { CartService } from '../../services/cart.service';
import { CheckoutService } from '../../services/checkout.service';
import { NotificationService } from '../../core/notification.service';

@Component({
    selector: 'app-header',
    templateUrl: './header.component.html',
    styleUrls: ['./header.component.scss'],
    standalone: false
})
export class HeaderComponent implements OnInit, OnDestroy {
  cartItemCount = 0;
  private routerSub?: Subscription;
  private cartSub?: Subscription;

  constructor(
    public authService: AuthService,
    private cartService: CartService,
    private checkoutService: CheckoutService,
    private router: Router,
    private notify: NotificationService
  ) { }

  ngOnInit() {
    this.cartService.refreshCartCount();
    this.cartSub = this.cartService.cartCount$.subscribe((count) => {
      this.cartItemCount = count;
    });
    this.routerSub = this.router.events
      .pipe(filter((event): event is NavigationEnd => event instanceof NavigationEnd))
      .subscribe(() => this.cartService.refreshCartCount());
  }

  ngOnDestroy(): void {
    if (this.routerSub) {
      this.routerSub.unsubscribe();
    }
    if (this.cartSub) {
      this.cartSub.unsubscribe();
    }
  }

  onCartClick(): void {
    if (!this.authService.isLoggedIn()) {
      this.notify.loginToGetAccess("Please log in to access your cart.");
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

  onJournalClick(): void {
    if (!this.authService.isLoggedIn()) {
      this.notify.loginToGetAccess("Please log in to access your journal.");
      return;
    }
    this.router.navigate(['/journal/purchased']);
  }

}
