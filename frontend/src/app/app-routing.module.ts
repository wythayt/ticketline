import {NgModule} from '@angular/core';
import {mapToCanActivate, RouterModule, Routes} from '@angular/router';
import {HomeComponent} from './components/home/home.component';
import {AuthGuard} from './guards/auth.guard';
import {MessageComponent} from './components/message/message.component';
import {UserLoginComponent} from "./components/user-auth/login/user-login.component";
import {UserRegisterComponent} from "./components/user-auth/register/user-register.component";
import {EventsComponent} from "./components/events/events.component";
import {PerformancesComponent} from "./components/performances/performances.component";
import {SeatmapSeatedComponent} from "./components/seatmap/seatmap-seated/seatmap-seated.component";
import {SeatmapSectorComponent} from "./components/seatmap/seatmap-sector/seatmap-sector.component";
import {StandingModalComponent} from "./components/seatmap/standing-modal/standing-modal.component";
import {SeatmapComponent} from "./components/seatmap/seatmap.component";
import {CartComponent} from "./components/cart/cart.component";
import { CheckoutComponent } from "./components/checkout/checkout.component";


const routes: Routes = [
  {path: '', component: HomeComponent},
  {path: 'login', component: UserLoginComponent},
  {path: 'register', component: UserRegisterComponent},
  {path: 'message', canActivate: mapToCanActivate([AuthGuard]), component: MessageComponent},
  {path: 'events', component: EventsComponent},
  {path: 'events/:id', component: PerformancesComponent},

  { path: 'tickets/:performanceId/seated', component: SeatmapSeatedComponent },
  { path: 'tickets/:performanceId/sector', component: SeatmapSectorComponent },
  { path: 'tickets/:performanceId/standing', component: StandingModalComponent },

  { path: 'seatmap/:performanceId', component: SeatmapComponent },
  { path: 'cart', component: CartComponent },
  {
    path: 'checkout/:checkoutId',
    component: CheckoutComponent
  },

  {path: '**', redirectTo: ''}
];

@NgModule({
  imports: [RouterModule.forRoot(routes, {useHash: true})],
  exports: [RouterModule]
})
export class AppRoutingModule {
}
