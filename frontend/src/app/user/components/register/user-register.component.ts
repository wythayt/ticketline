import {Component} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {UserRegistrationService} from '../../services/user-registration.service';
import {RegistrationRequest} from '../../dtos';

@Component({
  selector: 'app-user-register',
  templateUrl: './user-register.component.html',
  standalone: false,
  styleUrls: ['./user-register.component.scss']
})
export class UserRegisterComponent {
  form: FormGroup = this.fb.group({
    firstName: ['', [Validators.required, Validators.pattern(/^[A-Za-zÀ-ÖØ-öø-ÿ' -]+$/)]],
    lastName: ['', [Validators.required, Validators.pattern(/^[A-Za-zÀ-ÖØ-öø-ÿ' -]+$/)]],
    email: ['', [Validators.required, Validators.email]],
    phone: [''],
    password: ['', [Validators.required, Validators.minLength(8)]]
  });
  backendError: string | null = null;

  constructor(private fb: FormBuilder, private registration: UserRegistrationService) {
  }

  submit(): void {
    const payload: RegistrationRequest = this.form.getRawValue();
    void payload;
  }
}
