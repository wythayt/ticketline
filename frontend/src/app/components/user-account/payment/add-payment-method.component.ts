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
import { OnInit, OnDestroy } from '@angular/core';
import {MatFormFieldModule} from "@angular/material/form-field";
import {MatInputModule} from "@angular/material/input";
import {MatButtonModule} from "@angular/material/button";
import {RouterModule} from "@angular/router";
import {Router} from "@angular/router";
import {MatOption, MatSelect} from '@angular/material/select';
import { loadStripe, Stripe, StripeElements } from '@stripe/stripe-js';
import { Subscription, firstValueFrom } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-add-payment-method',
  templateUrl: './add-payment-method.component.html',
  styleUrls: ['./add-payment-method.component.scss'],

  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    RouterModule,
    MatSelect,
    MatOption
  ]
})
export class AddPaymentMethodComponent implements OnInit{
  paymentForm: FormGroup;
  backendError: string | null = null;
  stripeError: string | null = null;
  loading = false;

  countries = [
    {code: 'US', name: 'United States'},
    {code: 'AT', name: 'Austria'},
    {code: 'DE', name: 'Germany'},
    {code: 'PL', name: 'Poland'}
  ];

  private stripe: Stripe | null = null;
  private elements: StripeElements | null = null;
  private paymentElement: any = null;
  private stripePk = environment.stripePublishableKey;
  stripeReady = false;

  constructor(private fb: FormBuilder , private payments: UserPaymentService, private router: Router) {
    this.paymentForm = this.fb.group({
      line1: ['', [Validators.required]],
      line2: [''],
      city: ['', [Validators.required]],
      country: ['AT', Validators.required],
      postalCode: ['', Validators.required],
    });
  }

  get p() {
    return this.paymentForm.controls;
  }

  async ngOnInit() {
    this.stripe = await loadStripe(this.stripePk);
    if (!this.stripe) {
      this.stripeError = 'Stripe failed to load';
      return;
    }

    // 1) ask backend for SetupIntent clientSecret
    const { clientSecret } = await firstValueFrom(this.payments.createSetupIntent());

    // 2) mount Payment Element
    this.elements = this.stripe.elements({
      clientSecret,
      appearance: { theme: 'stripe' }
    });
    this.paymentElement = this.elements.create('payment');
    this.paymentElement.mount('#payment-element');
    this.stripeReady = true;
  }


  async submit() {
    this.backendError = null;
    this.stripeError = null;

    if (this.paymentForm.invalid) {
      this.paymentForm.markAllAsTouched();
      return;
    }
    if (!this.stripe || !this.elements) {
      this.stripeError = 'Stripe is not ready';
      return;
    }

    this.loading = true;
    try {
      // 3) confirm setup -> Stripe creates/attaches payment method and returns pm id
      const result = await this.stripe.confirmSetup({
        elements: this.elements,
        confirmParams: {
          // redirect: 'if_required' prevents full page redirect
          return_url: window.location.href
        },
        redirect: 'if_required'
      });

      if (result.error) {
        this.stripeError = result.error.message ?? 'Stripe error';
        return;
      }

      const setupIntent = result.setupIntent;
      const paymentRef = typeof setupIntent.payment_method === 'string'
        ? setupIntent.payment_method
        : setupIntent.payment_method?.id;

      if (!paymentRef) {
        this.stripeError = 'No payment method returned by Stripe';
        return;
      }

      // 4) send to backend (pm + billingAddress)
      const v = this.paymentForm.value;
      await firstValueFrom(this.payments.add({
        paymentRef,
        billingAddress: {
          line1: v.line1,
          line2: v.line2 || null,
          city: v.city,
          postalCode: v.postalCode,
          country: v.country
        }
      }));

      this.router.navigate(['/account']);
    } catch (e: any) {
      if (e?.status === 409) {
        this.backendError = 'This payment method is already added.';
      } else {
        this.backendError = e?.error?.message ?? 'Failed to add payment method';
      }
    } finally {
      this.loading = false;
    }
  }

  ngOnDestroy() {
    this.paymentElement?.unmount();
  }

  cancel(): void {
    this.paymentForm.reset({country: 'AT'});
  }
}
