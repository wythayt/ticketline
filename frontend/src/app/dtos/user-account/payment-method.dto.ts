import {AddressDto} from './address.dto';

export interface PaymentMethodDto {
  paymentRef: string;
  brand: string;
  last4: string;
  expMonth: number;
  expYear: number;
  billingAddress: AddressDto;
}
