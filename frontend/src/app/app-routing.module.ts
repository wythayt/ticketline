import {NgModule} from '@angular/core';
import {mapToCanActivate, RouterModule, Routes} from '@angular/router';
import {HomeComponent} from './components/home/home.component';
import {AuthGuard} from './guards/auth.guard';
import {MessageComponent} from './components/message/message.component';
import {UserLoginComponent} from "./components/user-auth/login/user-login.component";
import {UserRegisterComponent} from "./components/user-auth/register/user-register.component";
import {EventsComponent} from "./components/events/events.component";
import {PerformancesComponent} from "./components/performances/performances.component";
import {UserAuthGuard} from "./guards/user-auth/user-auth.guard";
import {UserAccountComponent} from "./components/user-account/user-account.component";
import {AlreadyAuthedGuard} from "./guards/user-auth/already-authed.guard";

const routes: Routes = [
  {path: '', component: HomeComponent},
  {path: 'login', component: UserLoginComponent, canActivate: [AlreadyAuthedGuard]},
  {path: 'register', component: UserRegisterComponent, canActivate: [AlreadyAuthedGuard]},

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

  {path: 'message', canActivate: mapToCanActivate([AuthGuard]), component: MessageComponent},
  {path: 'events', component: EventsComponent},
  {path: 'events/:id', component: PerformancesComponent},
  {path: '**', redirectTo: ''}
];

@NgModule({
  imports: [RouterModule.forRoot(routes, {useHash: true})],
  exports: [RouterModule]
})
export class AppRoutingModule {
}
