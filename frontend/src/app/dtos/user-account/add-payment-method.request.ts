import {AddressDto} from './address.dto';

export interface AddPaymentMethodRequest {
  paymentRef: string;
  billingAddress: AddressDto;
}
