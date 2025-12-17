import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

import { CartService } from '../../services/cart.service';
import { CheckoutService } from '../../services/checkout.service';

import { CartItemDto } from '../../dtos/cart-item';
import { TicketComponent } from './ticket/ticket.component';

@Component({
  selector: 'app-cart',
  templateUrl: './cart.component.html',
  styleUrls: ['./cart.component.scss'],
  standalone: true,
  imports: [
    TicketComponent
  ]
})
export class CartComponent implements OnInit {

  items: CartItemDto[] = [];
  total = 0;

  constructor(
    private cartService: CartService,
    private checkoutService: CheckoutService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadCart();
  }

  // загрузка корзины
  loadCart(): void {
    this.cartService.getItems().subscribe({
      next: (items) => {
        this.items = items;
        this.loadTotal();
      },
      error: (err) => {
        console.error('Failed to load cart items', err);
      }
    });
  }

  // загрузка общей суммы
  loadTotal(): void {
    this.cartService.getTotal().subscribe({
      next: (total) => {
        this.total = total;
      },
      error: (err) => {
        console.error('Failed to load total', err);
      }
    });
  }

  // удаление билета
  onDeleteItem(performanceId: number): void {
    this.cartService.deleteItem(performanceId).subscribe({
      next: () => this.loadCart(),
      error: (err) => {
        console.error('Failed to delete item', err);
      }
    });
  }

  // 🔥 САМОЕ ВАЖНОЕ — переход на checkout
  goToCheckout(): void {
    this.checkoutService.startCheckout().subscribe({
      next: (checkoutId: number) => {
        console.log('Checkout created with id:', checkoutId);
        this.router.navigate(['/checkout', checkoutId]);
      },
      error: (err) => {
        console.error('Checkout failed', err);
      }
    });
  }
}
