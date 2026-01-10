import { BrowserModule } from '@angular/platform-browser';
import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import {
  HTTP_INTERCEPTORS,
  provideHttpClient,
  withInterceptorsFromDi
} from '@angular/common/http';

import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { CommonModule } from '@angular/common';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';

import { HeaderComponent } from './components/header/header.component';
import { FooterComponent } from './components/footer/footer.component';
import { HomeComponent } from './components/home/home.component';
import { LoginComponent } from './components/login/login.component';
import { MessageComponent } from './components/message/message.component';
import { EventsComponent } from './components/events/events.component';

import { UserLoginComponent } from './components/user-auth/login/user-login.component';
import { UserRegisterComponent } from './components/user-auth/register/user-register.component';

import { NgbModule } from '@ng-bootstrap/ng-bootstrap';
import { MatSnackBarModule } from '@angular/material/snack-bar';

import { UserAuthInterceptor } from './interceptors/user-auth/user-auth.interceptor';
import { UserLayoutComponent } from './layouts/user-layout/user-layout.component';
import { AdminLayoutComponent } from './layouts/admin-layout/admin-layout.component';
import { AdminHeaderComponent } from './components/header/admin-header/admin-header.component';
import { UnlockRequestComponent } from './components/unlock-request/unlock-request.component';


@NgModule({
  declarations: [
    AppComponent,
    HeaderComponent,
    FooterComponent,
    LoginComponent,
    MessageComponent,
    UserLoginComponent,
    UserRegisterComponent,
    UserLayoutComponent,
    AdminLayoutComponent,
    AdminHeaderComponent,
    UnlockRequestComponent
  ],
  imports: [
    BrowserModule,
    CommonModule,
    BrowserAnimationsModule,

    AppRoutingModule,

    FormsModule,
    ReactiveFormsModule,

    NgbModule,
    MatSnackBarModule,

    // standalone components
    HomeComponent,
    EventsComponent
  ],
  providers: [
    provideHttpClient(withInterceptorsFromDi()),
    {
      provide: HTTP_INTERCEPTORS,
      useClass: UserAuthInterceptor,
      multi: true
    }
  ],
  bootstrap: [AppComponent]
})
export class AppModule {}
