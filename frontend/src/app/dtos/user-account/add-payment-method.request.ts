import {AddressDto} from './address.dto';

export interface AddPaymentMethodRequest {
  pspToken: string;
  brand: string;
  last4: string;
  expMonth: number;
  expYear: number;
  billingAddress: AddressDto;
}
