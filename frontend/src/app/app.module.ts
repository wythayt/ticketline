import {BrowserModule} from '@angular/platform-browser';
import {NgModule} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {HTTP_INTERCEPTORS, HttpClientModule, provideHttpClient, withInterceptorsFromDi} from '@angular/common/http';

import {AppRoutingModule} from './app-routing.module';
import {AppComponent} from './app.component';
import {HeaderComponent} from './components/header/header.component';
import {FooterComponent} from './components/footer/footer.component';
import {HomeComponent} from './components/home/home.component';
import {LoginComponent} from './components/login/login.component';
import {MessageComponent} from './components/message/message.component';
import {NgbModule} from '@ng-bootstrap/ng-bootstrap';
import {UserLoginComponent} from "./components/user-auth/login/user-login.component";
import {UserRegisterComponent} from "./components/user-auth/register/user-register.component";
import {MatSnackBarModule} from "@angular/material/snack-bar";
import {EventsComponent} from "./components/events/events.component";
import {CommonModule} from "@angular/common";
import {UserAuthInterceptor} from "./interceptors/user-auth/user-auth.interceptor";

@NgModule({
  declarations: [
    AppComponent,
    HeaderComponent,
    FooterComponent,
    LoginComponent,
    MessageComponent,
    UserLoginComponent,
    UserRegisterComponent
  ],
  bootstrap: [AppComponent],
  imports: [
    BrowserModule,
    CommonModule,
    AppRoutingModule,
    ReactiveFormsModule,
    NgbModule,
    FormsModule,
    EventsComponent,
    HomeComponent,
    MatSnackBarModule
  ],
  providers: [
    provideHttpClient(withInterceptorsFromDi()),
    {provide: HTTP_INTERCEPTORS, useClass: UserAuthInterceptor, multi: true},
  ]
})
export class AppModule {
}
