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

// NEWS standalone components
import { NewsOverviewComponent } from './components/news/news-overview/news-overview.component';
import { NewsDetailComponent } from './components/news/news-detail/news-detail.component';
import {NewsPastComponent} from "./components/news/news-past/news-past.component";
import {NewsCardComponent} from "./components/news/news-card/news-card.component";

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
    EventsComponent,
    NewsOverviewComponent,
    NewsDetailComponent,
    NewsCardComponent,
    NewsPastComponent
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
