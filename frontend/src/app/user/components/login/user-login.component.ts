import {Component} from '@angular/core';
import {FormBuilder, FormGroup, Validators, AbstractControl} from '@angular/forms';
import {UserAuthService} from '../../services/user-auth.service';
import {UserRegistrationService} from '../../services/user-registration.service';

@Component({
  selector: 'app-user-login',
  templateUrl: './user-login.component.html',
  standalone: false,
  styleUrls: ['./user-login.component.scss']
})
export class UserLoginComponent {

  form: FormGroup = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]]
  }, {updateOn: 'change'});

  registerForm: FormGroup = this.fb.group(
    {
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      repeatPassword: ['', Validators.required]
    },
    {
      validators: this.passwordMatchValidator,
      updateOn: 'change'
    }
  );

  submitted = false;
  submittedRegister = false;
  showRegister: boolean = false;


  constructor(
    private fb: FormBuilder,
    private auth: UserAuthService,
    private reg: UserRegistrationService
  ) {
  }

  submit(): void {
    this.submitted = true;

    if (this.form.invalid) {
      return;
    }
  }

  submitRegister() {
    this.submittedRegister = true;
    if (this.registerForm.invalid) {
      return;
    }

    const data = {
      firstName: this.rf.firstName.value,
      lastName: this.rf.lastName.value,
      email: this.rf.email.value,
      password: this.rf.password.value
    };

    this.reg.register(data).subscribe({
      next: () => console.log("Registered"),
      error: err => console.error(err)
    });
  }

  passwordMatchValidator(control: AbstractControl) {
    const pass = control.get('password')?.value;
    const repeat = control.get('repeatPassword')?.value;

    return pass === repeat ? null : {passwordMismatch: true};
  }

  get f() {
    return this.form.controls;
  }

  get rf() {
    return this.registerForm.controls;
  }

  switchToRegister() {
    this.showRegister = true;
  }

  switchToLogin() {
    this.showRegister = false;
  }
}
