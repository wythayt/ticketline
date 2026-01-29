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
import { CheckoutShellComponent } from './components/checkout/checkout-shell/checkout-shell.component';
import { PaymentMethodListComponent } from './components/checkout/payment-method-list/payment-method-list.component';
import { NewCardPaymentComponent } from './components/checkout/new-card-payment/new-card-payment.component';
import { ShippingAddressComponent } from './components/checkout/shipping-address/shipping-address.component';

import { JournalPageComponent } from './components/journal/journal-page.component';
import { PurchasedJournalComponent } from './components/journal/pages/purchased/purchased-journal.component';
import { PastJournalComponent } from './components/journal/pages/past/past-journal.component';
import { CanceledJournalComponent } from './components/journal/pages/canceled/canceled-journal.component';
import { ReservationsJournalComponent } from './components/journal/pages/reservations/reservations-journal.component';

import { AuthGuard } from './guards/auth.guard';
import { UserAuthGuard } from './guards/user-auth/user-auth.guard';
import { AlreadyAuthedGuard } from './guards/user-auth/already-authed.guard';
import { AdminRedirectGuard } from './guards/user-auth/admin-redirect.guard';
import { AlreadyAuthGuard } from './guards/already.auth.guard';
import { SeatmapAuthGuard } from './guards/seatmap.auth.guard';

import { SearchFilterComponent } from './components/search/search-filter.component';

import { AdminLayoutComponent } from './layouts/admin-layout/admin-layout.component';
import { AdminGuard } from './guards/user-auth/admin-auth.guard';
import { AdminResolveIssueComponent } from './components/admin/resolve-issue/admin-resolve-issue.component';
import { AdminResolveIssueInfoComponent } from './components/admin/resolve-issue/info/admin-resolve-issue-info.component';
import { CreateUserComponent } from './components/admin/create-user/create-user.component';
import { CreateNewsComponent } from './components/admin/create-news/create-news.component';
import { AdminUserSearchComponent } from './components/admin/user-search/admin-user-search.component';
import { CreateEventComponent } from './components/admin/create-event/create-event.component';
import { CreatePerformanceComponent } from './components/admin/create-performance/create-performance.component';

import { ForgotPasswordPageComponent } from './components/user-auth/forgot-password/forgot-password-page.component';
import { ForgotPasswordSentComponent } from './components/user-auth/forgot-password/sent/forgot-password-sent.component';
import { ResetPasswordPageComponent } from './components/user-auth/forgot-password/password-reset/reset-password-page.component';
import { UnlockRequestComponent } from './components/unlock-request/unlock-request.component';

import { NewsOverviewComponent } from './components/news/news-overview/news-overview.component';
import { NewsDetailComponent } from './components/news/news-detail/news-detail.component';
import { NewsPastComponent } from './components/news/news-past/news-past.component';

import { MerchComponent } from './components/merch-and-rewards/merch.component';
import { MyPointsComponent } from './components/merch-and-rewards/my-points/my-points.component';

const routes: Routes = [
  // Public
  { path: '', component: HomeComponent, canActivate: [AdminRedirectGuard] },

  { path: 'login', component: UserLoginComponent, canActivate: [AlreadyAuthedGuard] },
  { path: 'register', component: UserRegisterComponent, canActivate: [AlreadyAuthedGuard] },
  { path: 'unlock-request', component: UnlockRequestComponent, canActivate: [AlreadyAuthedGuard] },
  { path: 'forgot-password', component: ForgotPasswordPageComponent, canActivate: [AlreadyAuthedGuard] },
  { path: 'forgot-password/sent', component: ForgotPasswordSentComponent, canActivate: [AlreadyAuthedGuard] },
  { path: 'reset-password', component: ResetPasswordPageComponent },

  // User area
  {
    path: '',
    canActivateChild: [AdminRedirectGuard],
    children: [
      { path: '', component: HomeComponent },
      { path: 'events', component: EventsComponent },
      { path: 'events/:id', component: PerformancesComponent },
      { path: 'message', component: MessageComponent, canActivate: mapToCanActivate([AuthGuard]) },

      { path: 'tickets/:performanceId/seated', canActivate: [AlreadyAuthGuard], component: SeatmapSeatedComponent },
      { path: 'tickets/:performanceId/sector', canActivate: [AlreadyAuthGuard], component: SeatmapSectorComponent },
      { path: 'tickets/:performanceId/standing', canActivate: [AlreadyAuthGuard], component: StandingModalComponent },
      { path: 'seatmap/:performanceId', canActivate: [AlreadyAuthGuard], component: SeatmapComponent },

      { path: 'cart', canActivate: [AlreadyAuthGuard], component: CartComponent },

      {
        path: 'checkout/:checkoutId',
        component: CheckoutShellComponent,
        children: [
          { path: '', pathMatch: 'full', redirectTo: 'payment-method' },
          { path: 'address', component: ShippingAddressComponent },
          { path: 'payment-method', component: PaymentMethodListComponent },
          { path: 'payment-method/new', component: NewCardPaymentComponent }
        ]
      },

      /**
       * News
       * - /news: public overview (guests allowed)
       * - /news/past: archived news (authenticated only)
       * - /news/:id: detail is public, component decides which API to call
       */
      { path: 'news', component: NewsOverviewComponent },
      { path: 'news/past', component: NewsPastComponent, canActivate: [UserAuthGuard] },
      { path: 'news/:id', component: NewsDetailComponent },

      { path: 'search-filter', component: SearchFilterComponent },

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
      }
    ]
  },

  // Admin area
  {
    path: 'admin',
    component: AdminLayoutComponent,
    canActivate: [AdminGuard],
    canActivateChild: [AdminGuard],
    data: { hideHeader: true },
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'resolve-issue', data: { hideHeader: true } },
      { path: 'user-search', component: AdminUserSearchComponent, data: { hideHeader: true } },
      { path: 'resolve-issue', component: AdminResolveIssueComponent, data: { hideHeader: true } },
      { path: 'resolve-issue/:id', component: AdminResolveIssueInfoComponent, data: { hideHeader: true } },
      { path: 'create-user', component: CreateUserComponent, data: { hideHeader: true } },
      { path: 'create-news', component: CreateNewsComponent, data: { hideHeader: true } },
      { path: 'create-event', component: CreateEventComponent, data: { hideHeader: true } },
      { path: 'create-performance', component: CreatePerformanceComponent, data: { hideHeader: true } }
    ]
  },

  // Journal
  {
    path: 'journal',
    component: JournalPageComponent,
    canActivate: [AdminRedirectGuard, AlreadyAuthGuard],
    data: { hideHeader: true },
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'purchased', data: { hideHeader: true } },
      { path: 'purchased', component: PurchasedJournalComponent, data: { hideHeader: true } },
      { path: 'past', component: PastJournalComponent, data: { hideHeader: true } },
      { path: 'canceled', component: CanceledJournalComponent, data: { hideHeader: true } },
      { path: 'reservations', component: ReservationsJournalComponent, data: { hideHeader: true } }
    ]
  },

  { path: 'merch', component: MerchComponent, canActivate: [AdminRedirectGuard] },
  { path: 'my-points', component: MyPointsComponent, canActivate: [AdminRedirectGuard] },

  // Fallback
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule]
})
export class AppRoutingModule {}
