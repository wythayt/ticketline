import {Component} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {UserAuthService} from '../../services/user-auth.service';
import {LoginRequest} from '../../dtos';

@Component({
  selector: 'app-user-login',
  templateUrl: './user-login.component.html',
  standalone: false,
  styleUrls: ['./user-login.component.scss']
})
export class UserLoginComponent {
  form: FormGroup = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]]
  });
  loading = false;
  backendError: string | null = null;

  constructor(private fb: FormBuilder, private auth: UserAuthService) {
  }

  submit(): void {
    const payload: LoginRequest = this.form.getRawValue();
    void payload;
  }

  gotoRegister(): void {
    // skeleton
  }
}
