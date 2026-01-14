import { NgModule } from '@angular/core';
import { RouterModule, Routes, mapToCanActivate } from '@angular/router';

import { HomeComponent } from './components/home/home.component';
import { MessageComponent } from './components/message/message.component';
import { EventsComponent } from './components/events/events.component';
import { PerformancesComponent } from './components/performances/performances.component';

import { UserLoginComponent } from './components/user-auth/login/user-login.component';
import { UserRegisterComponent } from './components/user-auth/register/user-register.component';
import { UserAccountComponent } from './components/user-account/user-account.component';

import { SeatmapSeatedComponent } from './components/seatmap/seatmap-seated/seatmap-seated.component';
import { SeatmapSectorComponent } from './components/seatmap/seatmap-sector/seatmap-sector.component';
import { StandingModalComponent } from './components/seatmap/standing-modal/standing-modal.component';
import { SeatmapComponent } from './components/seatmap/seatmap.component';

import { CartComponent } from './components/cart/cart.component';
import { CheckoutComponent } from './components/checkout/checkout.component';

import { AuthGuard } from './guards/auth.guard';
import { UserAuthGuard } from './guards/user-auth/user-auth.guard';
import { AlreadyAuthedGuard } from './guards/user-auth/already-authed.guard';

// NEWS (standalone)
import { NewsOverviewComponent } from './components/news/news-overview/news-overview.component';
import { NewsDetailComponent } from './components/news/news-detail/news-detail.component';
import { NewsPastComponent } from './components/news/news-past/news-past.component';

const routes: Routes = [

  // ------------------------------------------------------------------
  // Public
  // ------------------------------------------------------------------
  { path: '', component: HomeComponent },

  { path: 'login', component: UserLoginComponent, canActivate: [AlreadyAuthedGuard] },
  { path: 'register', component: UserRegisterComponent, canActivate: [AlreadyAuthedGuard] },

  { path: 'events', component: EventsComponent },
  { path: 'events/:id', component: PerformancesComponent },

  { path: 'message', component: MessageComponent, canActivate: mapToCanActivate([AuthGuard]) },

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
  { path: 'tickets/:performanceId/seated', component: SeatmapSeatedComponent },
  { path: 'tickets/:performanceId/sector', component: SeatmapSectorComponent },
  { path: 'tickets/:performanceId/standing', component: StandingModalComponent },

  { path: 'seatmap/:performanceId', component: SeatmapComponent },

  // ------------------------------------------------------------------
  // Cart / Checkout
  // ------------------------------------------------------------------
  { path: 'cart', component: CartComponent },
  { path: 'checkout/:checkoutId', component: CheckoutComponent, canActivate: [UserAuthGuard] },

  // ------------------------------------------------------------------
  // User Account (protected)
  // ------------------------------------------------------------------
  {
    path: 'account',
    canActivate: [UserAuthGuard],
    canActivateChild: [UserAuthGuard],
    children: [
      { path: '', pathMatch: 'full', component: UserAccountComponent },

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
  // Fallback
  // ------------------------------------------------------------------
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule]
})
export class AppRoutingModule {}
