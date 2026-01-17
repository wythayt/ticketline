import {NgModule} from '@angular/core';
import {RouterModule, Routes, mapToCanActivate} from '@angular/router';

import {HomeComponent} from './components/home/home.component';
import {MessageComponent} from './components/message/message.component';
import {EventsComponent} from './components/events/events.component';
import {PerformancesComponent} from './components/performances/performances.component';

import {UserLoginComponent} from './components/user-auth/login/user-login.component';
import {UserRegisterComponent} from './components/user-auth/register/user-register.component';
import {UserAccountComponent} from './components/user-account/user-account.component';

import {SeatmapSeatedComponent} from './components/seatmap/seatmap-seated/seatmap-seated.component';
import {SeatmapSectorComponent} from './components/seatmap/seatmap-sector/seatmap-sector.component';
import {StandingModalComponent} from './components/seatmap/standing-modal/standing-modal.component';
import {SeatmapComponent} from './components/seatmap/seatmap.component';

import {CartComponent} from './components/cart/cart.component';
import {CheckoutShellComponent} from './components/checkout/checkout-shell/checkout-shell.component';
import {PaymentMethodListComponent} from './components/checkout/payment-method-list/payment-method-list.component';
import {NewCardPaymentComponent} from './components/checkout/new-card-payment/new-card-payment.component';
import {ShippingAddressComponent} from './components/checkout/shipping-address/shipping-address.component';
import {JournalPageComponent} from './components/journal/journal-page.component';
import {PurchasedJournalComponent} from './components/journal/pages/purchased/purchased-journal.component';
import {PastJournalComponent} from './components/journal/pages/past/past-journal.component';
import {CanceledJournalComponent} from './components/journal/pages/canceled/canceled-journal.component';
import {ReservationsJournalComponent} from './components/journal/pages/reservations/reservations-journal.component';

import {AuthGuard} from './guards/auth.guard';
import {UserAuthGuard} from './guards/user-auth/user-auth.guard';
import {AlreadyAuthedGuard} from './guards/user-auth/already-authed.guard';

// NEWS (standalone)
import {NewsOverviewComponent} from './components/news/news-overview/news-overview.component';
import {NewsDetailComponent} from './components/news/news-detail/news-detail.component';
import {NewsPastComponent} from './components/news/news-past/news-past.component';
import {MerchComponent} from "./components/merch-and-rewards/merch.component";
import {MyPointsComponent} from "./components/merch-and-rewards/my-points/my-points.component";

const routes: Routes = [

  // ------------------------------------------------------------------
  // Public
  // ------------------------------------------------------------------
  {path: '', component: HomeComponent},

  {path: 'login', component: UserLoginComponent, canActivate: [AlreadyAuthedGuard]},
  {path: 'register', component: UserRegisterComponent, canActivate: [AlreadyAuthedGuard]},

  {path: 'events', component: EventsComponent},
  {path: 'events/:id', component: PerformancesComponent},

  {path: 'message', component: MessageComponent, canActivate: mapToCanActivate([AuthGuard])},

  // ------------------------------------------------------------------
  // News
  // ------------------------------------------------------------------
  {
    path: 'news',
    component: NewsOverviewComponent
  },


  {
    path: 'news/past',
    component: NewsPastComponent,
    canActivate: [UserAuthGuard]
  },


  {
    path: 'news/:id',
    component: NewsDetailComponent
  },

  // ------------------------------------------------------------------
  // Seatmap / Tickets
  // ------------------------------------------------------------------
  {path: 'tickets/:performanceId/seated', component: SeatmapSeatedComponent},
  {path: 'tickets/:performanceId/sector', component: SeatmapSectorComponent},
  {path: 'tickets/:performanceId/standing', component: StandingModalComponent},

  {path: 'seatmap/:performanceId', component: SeatmapComponent},

  // ------------------------------------------------------------------
  // Cart / Checkout
  // ------------------------------------------------------------------
  {path: 'cart', component: CartComponent},
  {
    path: 'checkout/:checkoutId',
    component: CheckoutShellComponent,
    children: [
      {path: '', pathMatch: 'full', redirectTo: 'payment-method'},
      {path: 'address', component: ShippingAddressComponent},
      {path: 'payment-method', component: PaymentMethodListComponent},
      {path: 'payment-method/new', component: NewCardPaymentComponent}
    ]
  },

  // ------------------------------------------------------------------
  // User Account (protected)
  // ------------------------------------------------------------------
  {
    path: 'account',
    canActivate: [UserAuthGuard],
    canActivateChild: [UserAuthGuard],
    children: [
      {path: '', pathMatch: 'full', component: UserAccountComponent},

      {
        path: 'edit',
        loadComponent: () =>
          import('./components/user-account/edit/user-account-edit.component')
            .then(m => m.UserAccountEditComponent)
      },

      {
        path: 'payments',
        loadComponent: () =>
          import('./components/user-account/payment/add-payment-method.component')
            .then(m => m.AddPaymentMethodComponent)
      }
    ]
  },

  // ------------------------------------------------------------------
  // Journal
  // ------------------------------------------------------------------
  {
    path: 'journal',
    component: JournalPageComponent,
    data: {hideHeader: true},
    children: [
      {path: '', pathMatch: 'full', redirectTo: 'purchased', data: {hideHeader: true}},
      {path: 'purchased', component: PurchasedJournalComponent, data: {hideHeader: true}},
      {path: 'past', component: PastJournalComponent, data: {hideHeader: true}},
      {path: 'canceled', component: CanceledJournalComponent, data: {hideHeader: true}},
      {path: 'reservations', component: ReservationsJournalComponent, data: {hideHeader: true}}
    ]
  },

  {path: 'merch', component: MerchComponent},
  {path: 'my-points', component: MyPointsComponent},


  // ------------------------------------------------------------------
  // Fallback
  // ------------------------------------------------------------------
  {path: '**', redirectTo: ''}
];

@NgModule({
  imports: [RouterModule.forRoot(routes, {useHash: true})],
  exports: [RouterModule]
})
export class AppRoutingModule {
}
