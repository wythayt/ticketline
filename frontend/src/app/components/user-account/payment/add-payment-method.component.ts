import {Component} from '@angular/core';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators,
  AbstractControl
} from '@angular/forms';
import {AddPaymentMethodRequest} from "../../../dtos/user-account/add-payment-method.request";
import {UserPaymentService} from "../../../services/user-account/user-payment.service";

import {MatFormFieldModule} from "@angular/material/form-field";
import {MatInputModule} from "@angular/material/input";
import {MatButtonModule} from "@angular/material/button";
import {RouterLink} from "@angular/router";
import {MatOption, MatSelect} from '@angular/material/select';

@Component({
  selector: 'app-add-payment-method',
  templateUrl: './add-payment-method.component.html',
  styleUrls: ['./add-payment-method.component.scss'],

  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    RouterLink,
    MatSelect,
    MatOption
  ]
})
export class AddPaymentMethodComponent {
  paymentForm: FormGroup;
  backendError: string | null = null;

  countries = [
    {code: 'US', name: 'United States'},
    {code: 'AT', name: 'Austria'},
    {code: 'DE', name: 'Germany'},
    {code: 'PL', name: 'Poland'}
  ];

  constructor(private fb: FormBuilder /*, private payments: UserPaymentService*/) {
    this.paymentForm = this.fb.group({
      cardNumber: ['', [Validators.required, Validators.pattern(/^[\d\s]{12,19}$/)]],
      exp: ['', [Validators.required, Validators.pattern(/^\s*(0[1-9]|1[0-2])\s*\/\s*\d{2}\s*$/)]],
      cvc: ['', [Validators.required, Validators.pattern(/^\d{3,4}$/)]],
      country: ['US', Validators.required],
      postalCode: ['', Validators.required]
    });
  }

  get p() {
    return this.paymentForm.controls as any;
  }

  submit(): void {
    if (this.paymentForm.invalid) {
      this.paymentForm.markAllAsTouched();
      return;
    }

    console.log('add card (design only):', this.paymentForm.value);
  }

  cancel(): void {
    this.paymentForm.reset({country: 'US'});
  }
}
