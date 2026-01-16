import {NgModule} from '@angular/core';
import {mapToCanActivate, RouterModule, Routes} from '@angular/router';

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
import {CheckoutComponent} from './components/checkout/checkout.component';

import {AuthGuard} from './guards/auth.guard';
import {UserAuthGuard} from './guards/user-auth/user-auth.guard';
import {AlreadyAuthedGuard} from './guards/user-auth/already-authed.guard';

import {UserLayoutComponent} from './layouts/user-layout/user-layout.component';
import {AdminLayoutComponent} from './layouts/admin-layout/admin-layout.component';
import {AdminGuard} from './guards/user-auth/admin-auth.guard';
import {AdminResolveIssueComponent} from './components/admin/resolve-issue/admin-resolve-issue.component';
import {ForgotPasswordPageComponent} from "./components/user-auth/forgot-password/forgot-password-page.component";
import {ForgotPasswordSentComponent} from "./components/user-auth/forgot-password/sent/forgot-password-sent.component";
import {ResetPasswordPageComponent} from "./components/user-auth/forgot-password/password-reset/reset-password-page.component";
import { UnlockRequestComponent } from './components/unlock-request/unlock-request.component';
import { AdminResolveIssueInfoComponent } from './components/admin/resolve-issue/info/admin-resolve-issue-info.component';
import { CreateUserComponent } from './components/admin/create-user/create-user.component';


const routes: Routes = [

  // ------------------------------------------------------------------
  // Public(no header)
  // ------------------------------------------------------------------

  { path: 'login', component: UserLoginComponent, canActivate: [AlreadyAuthedGuard] },
  { path: 'register', component: UserRegisterComponent, canActivate: [AlreadyAuthedGuard] },
  { path: 'unlock-request', component: UnlockRequestComponent, canActivate: [AlreadyAuthedGuard] },
  {path: 'forgot-password', component: ForgotPasswordPageComponent, canActivate: [AlreadyAuthedGuard]},
  {path: 'forgot-password/sent', component: ForgotPasswordSentComponent, canActivate: [AlreadyAuthedGuard]},
  {path: 'reset-password', component: ResetPasswordPageComponent},
  // ---------------------------------------------------
  // USER AREA (with UserLayout + header)
  // ---------------------------------------------------


  {
    path: '',
    component: UserLayoutComponent,
    children: [
      {path: '', component: HomeComponent},
      {path: 'events', component: EventsComponent},
      {path: 'events/:id', component: PerformancesComponent},
      {path: 'message', component: MessageComponent, canActivate: mapToCanActivate([AuthGuard])},
      {path: 'tickets/:performanceId/seated', component: SeatmapSeatedComponent},
      {path: 'tickets/:performanceId/sector', component: SeatmapSectorComponent},
      {path: 'tickets/:performanceId/standing', component: StandingModalComponent},
      {path: 'seatmap/:performanceId', component: SeatmapComponent},
      {path: 'cart', component: CartComponent},
      {path: 'checkout/:checkoutId', component: CheckoutComponent, canActivate: [UserAuthGuard]},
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
      }
    ]
  },
  {
    path: 'admin',
    component: AdminLayoutComponent,
    canActivate: [AdminGuard],
    canActivateChild: [AdminGuard],
    children: [
      {path: '', pathMatch: 'full', redirectTo: 'resolve-issue'},
      {path: 'resolve-issue', component: AdminResolveIssueComponent},
      {path: 'resolve-issue/:id', component: AdminResolveIssueInfoComponent},
      {path: 'create-user', component: CreateUserComponent}
    ]
  },
  {path: '**', redirectTo: ''}
];

@NgModule({
  imports: [RouterModule.forRoot(routes, {useHash: true})],
  exports: [RouterModule]
})
export class AppRoutingModule {
}
