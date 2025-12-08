import {BrowserModule} from '@angular/platform-browser';
import {NgModule} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {HttpClientModule, provideHttpClient, withInterceptorsFromDi} from '@angular/common/http';

import {AppRoutingModule} from './app-routing.module';
import {AppComponent} from './app.component';
import {HeaderComponent} from './components/header/header.component';
import {FooterComponent} from './components/footer/footer.component';
import {HomeComponent} from './components/home/home.component';
import {LoginComponent} from './components/login/login.component';
import {MessageComponent} from './components/message/message.component';
import {NgbModule} from '@ng-bootstrap/ng-bootstrap';
import {httpInterceptorProviders} from './interceptors';
import {UserLoginComponent} from "./components/user-auth/login/user-login.component";
import {UserRegisterComponent} from "./components/user-auth/register/user-register.component";
import {BrowserAnimationsModule} from "@angular/platform-browser/animations";
import {MatSnackBarModule} from "@angular/material/snack-bar";
import {EventsComponent} from "./components/events/events.component";
import {CommonModule} from "@angular/common";

@NgModule({ declarations: [
        AppComponent,
        HeaderComponent,
        FooterComponent,
        LoginComponent,
        MessageComponent,
        UserLoginComponent,
        UserRegisterComponent
    ],
    bootstrap: [AppComponent], imports: [BrowserModule,
    CommonModule,
    AppRoutingModule,
    ReactiveFormsModule,
    NgbModule,
    FormsModule, EventsComponent, HomeComponent, BrowserAnimationsModule, MatSnackBarModule, HttpClientModule], providers: [httpInterceptorProviders, provideHttpClient(withInterceptorsFromDi())] })
export class AppModule {
}
