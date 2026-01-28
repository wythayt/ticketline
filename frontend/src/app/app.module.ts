import {BrowserModule} from '@angular/platform-browser';
import {NgModule} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {
  HTTP_INTERCEPTORS,
  provideHttpClient,
  withInterceptorsFromDi
} from '@angular/common/http';

import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CommonModule} from '@angular/common';

import {AppRoutingModule} from './app-routing.module';
import {AppComponent} from './app.component';

import {HeaderComponent} from './components/header/header.component';
import {FooterComponent} from './components/footer/footer.component';
import {HomeComponent} from './components/home/home.component';
import {LoginComponent} from './components/login/login.component';
import {MessageComponent} from './components/message/message.component';
import {EventsComponent} from './components/events/events.component';
import {JournalPageComponent} from './components/journal/journal-page.component';
import {UserLoginComponent} from './components/user-auth/login/user-login.component';
import {UserRegisterComponent} from './components/user-auth/register/user-register.component';
import {PurchasedJournalComponent} from './components/journal/pages/purchased/purchased-journal.component';
import {PastJournalComponent} from './components/journal/pages/past/past-journal.component';
import {CanceledJournalComponent} from './components/journal/pages/canceled/canceled-journal.component';
import {ReservationsJournalComponent} from './components/journal/pages/reservations/reservations-journal.component';
import {JournalTicketComponent} from './components/journal/journal-ticket/journal-ticket.component';

import {NgbModule} from '@ng-bootstrap/ng-bootstrap';
import {MatSnackBarModule} from '@angular/material/snack-bar';
import {MatDialogModule} from '@angular/material/dialog';

import {UserAuthInterceptor} from './interceptors/user-auth/user-auth.interceptor';
import {UserLayoutComponent} from './layouts/user-layout/user-layout.component';
import {AdminLayoutComponent} from './layouts/admin-layout/admin-layout.component';
import {AdminHeaderComponent} from './components/header/admin-header/admin-header.component';
import {UnlockRequestComponent} from './components/unlock-request/unlock-request.component';


import {NewsOverviewComponent} from './components/news/news-overview/news-overview.component';
import {NewsDetailComponent} from './components/news/news-detail/news-detail.component';
import {NewsPastComponent} from './components/news/news-past/news-past.component';
import {NewsCardComponent} from './components/news/news-card/news-card.component';


import {CreateEventComponent} from './components/admin/create-event/create-event.component';
import {CreatePerformanceComponent} from "./components/admin/create-performance/create-performance.component";

@NgModule({
  declarations: [
    AppComponent,
    HeaderComponent,
    LoginComponent,
    MessageComponent,
    UserLoginComponent,
    UserRegisterComponent,
    UserLayoutComponent,
    AdminLayoutComponent,
    AdminHeaderComponent,
    UnlockRequestComponent,
    JournalPageComponent,
    PurchasedJournalComponent,
    PastJournalComponent,
    CanceledJournalComponent,
    ReservationsJournalComponent,
    JournalTicketComponent
  ],
  imports: [
    BrowserModule,
    CommonModule,
    BrowserAnimationsModule,
    FooterComponent,
    AppRoutingModule,

    FormsModule,
    ReactiveFormsModule,

    NgbModule,
    MatSnackBarModule,
    MatDialogModule,

    // standalone components
    HomeComponent,
    EventsComponent,
    NewsOverviewComponent,
    NewsDetailComponent,
    NewsCardComponent,
    NewsPastComponent,
    FooterComponent,
    CreateEventComponent,
    CreatePerformanceComponent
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
