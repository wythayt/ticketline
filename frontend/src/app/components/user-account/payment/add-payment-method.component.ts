import {Component} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {AddPaymentMethodRequest} from "../../../dtos/user-account/add-payment-method.request";
import {UserPaymentService} from "../../../services/user-account/user-payment.service";

@Component({
  selector: 'app-add-payment-method',
  templateUrl: './add-payment-method.component.html',
  styleUrls: ['./add-payment-method.component.scss']
})
export class AddPaymentMethodComponent {
  paymentForm: FormGroup;
  billingAddressForm: FormGroup;
  backendError: string | null = null;

  constructor(private fb: FormBuilder, private payments: UserPaymentService) {
    this.paymentForm = this.fb.group({
      pspToken: ['', Validators.required],
      brand: ['', Validators.required],
      last4: ['', Validators.required],
      expMonth: [null, Validators.required],
      expYear: [null, Validators.required]
    });

    this.billingAddressForm = this.fb.group({
      line1: ['', Validators.required],
      line2: [''],
      city: ['', Validators.required],
      postalCode: ['', Validators.required],
      country: ['', Validators.required]
    });
  }

  submit(): void {
    if (this.paymentForm.valid && this.billingAddressForm.valid) {
      const req: AddPaymentMethodRequest = {
        ...this.paymentForm.value,
        billingAddress: this.billingAddressForm.value
      };
      this.payments.add(req).subscribe();
    }
  }

  cancel(): void {
    this.backendError = null;
    this.paymentForm.reset();
    this.billingAddressForm.reset();
  }
}
