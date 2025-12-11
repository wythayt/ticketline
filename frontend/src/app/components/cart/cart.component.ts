import { Component, OnInit } from '@angular/core';
import { CartService } from '../../services/cart.service';
import { CartItemDto } from '../../dtos/cart-item';
import {TicketComponent} from "./ticket/ticket.component";
import {AuthService} from "../../services/auth.service";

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
  userId = this.authService.getUserId();



  // TEST DATA
  private testTickets: CartItemDto[] = [
    {
      id: 1,
      title: 'Brisbane Entertainment Centre',
      place: 'Australia • Indoor Theater • 2h 30m',
      date: '2025-12-05T19:30:00',
      price: 221.5,
      quantity: 1,
      unavailable: false
    },
    {
      id: 2,
      title: 'Symphony Hall',
      place: 'USA • Classic Orchestra',
      date: '2025-05-15T18:00:00',
      price: 180.00,
      quantity: 2,
      unavailable: true
    },
    {
      id: 3,
      title: 'Vienna Staatsoper',
      place: 'Austria • Opera',
      date: '2025-07-11T20:00:00',
      price: 250.00,
      quantity: 1,
      unavailable: false
    }
  ];

  constructor(private cartService: CartService, private authService: AuthService) {
    if(this.userId === null) {
      this.userId = -1; //todo change it in the future
    }
  }

  ngOnInit() {
    // Only hardcoded test data and hardcoded total used
    //this.items = this.testTickets;
    //this.total = 471.5;
    this.loadCart();
  }

  onDeleteItem(performanceId: number) {
    this.cartService.deleteItem(this.userId, performanceId).subscribe(() => this.loadCart());
  }

  loadCart() {
    this.cartService.getItems(this.userId).subscribe(items => {
      this.items = items;
      this.loadTotal();
    });
  }

  checkout() {
    this.cartService.checkout(this.userId).subscribe(() => {
      this.loadCart();
      alert('Checkout successful!');
    });
  }

  loadTotal() {
    this.cartService.getTotal(this.userId).subscribe(total => this.total = total);
  }
}
