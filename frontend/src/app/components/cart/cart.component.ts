import { Component, OnInit } from '@angular/core';
import { CartService } from '../../services/cart.service';
import { CartItemDto } from '../../dtos/cart-item';
import {TicketComponent} from "./ticket/ticket.component";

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


  constructor(private cartService: CartService) {
  }

  ngOnInit() {
    // Only hardcoded test data and hardcoded total used
    //this.items = this.testTickets;
    //this.total = 471.5;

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

  checkout() {
    this.cartService.checkout().subscribe(() => {
      this.loadCart();
      alert('Checkout successful!');
    });
  }

  loadTotal() {
    this.cartService.getTotal().subscribe(total => this.total = total);
  }
}
