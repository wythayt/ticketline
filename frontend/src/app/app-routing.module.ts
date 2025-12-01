import {NgModule} from '@angular/core';
import {mapToCanActivate, RouterModule, Routes} from '@angular/router';
import {HomeComponent} from './components/home/home.component';
import {LoginComponent} from './components/login/login.component';
import {AuthGuard} from './guards/auth.guard';
import {MessageComponent} from './components/message/message.component';
import { EventsComponent } from './components/events/events.component';
import {PerformancesComponent} from "./components/performances/performances.component";

const routes: Routes = [
  {path: '', component: HomeComponent},
  { path: 'events', component: EventsComponent },
  {path: 'login', component: LoginComponent},
  {path: 'performances/:id', component: PerformancesComponent},
  {path: 'message', canActivate: mapToCanActivate([AuthGuard]), component: MessageComponent}
];

@NgModule({
  imports: [RouterModule.forRoot(routes, {useHash: true})],
  exports: [RouterModule]
})
export class AppRoutingModule {
}
