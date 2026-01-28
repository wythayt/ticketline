import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { UserAuthService } from '../../../services/user-auth/user-auth.service';

@Component({
  standalone: false,
  selector: 'app-admin-header',
  templateUrl: './admin-header.component.html',
  styleUrls: ['./admin-header.component.scss']
})
export class AdminHeaderComponent {
  constructor(protected auth: UserAuthService, private router: Router) {}

  logout(): void {
    this.auth.logout();
  }
}
