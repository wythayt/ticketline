import {PaymentMethodDto} from "./payment-method.dto";

export interface ProfileDto {
  firstName: string;
  lastName: string;
  email: string;
  createdAt: string;
  updatedAt: string;
}

export interface AccountOverviewDto {
  profile: ProfileDto;
  paymentMethods: PaymentMethodDto[];
}
