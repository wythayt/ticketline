import { Component, OnInit } from '@angular/core';
import { CartService } from '../../services/cart.service';
import { CartItemDto } from '../../dtos/cart-item';
import { TicketComponent } from "./ticket/ticket.component";
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-cart',
  templateUrl: './cart.component.html',
  styleUrls: ['./cart.component.scss'],
  standalone: true,
  imports: [
    TicketComponent,
    RouterLink
  ]
})
export class CartComponent implements OnInit {
  items: CartItemDto[] = [];
  total = 0;

  constructor(private cartService: CartService) {}

  ngOnInit() {
    this.loadCart();
  }

  onDeleteItem(performanceId: number) {
    this.cartService.deleteItem(performanceId).subscribe(() => this.loadCart());
  }

  loadCart() {
    this.cartService.getItems().subscribe(items => {
      this.items = items;
      this.loadTotal();
    });
  }

  loadTotal() {
    this.cartService.getTotal().subscribe(total => this.total = total);
  }
}
