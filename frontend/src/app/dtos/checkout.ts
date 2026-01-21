export type CheckoutStatus =
  | 'OPEN'
  | 'PAID'
  | 'CANCELLED'
  | 'EXPIRED';

export interface CheckoutDto {
  checkoutId: number;
  status: CheckoutStatus;
  expiresAt: string;
  secondsLeft: number;
  totalPrice: number;
  rewardPointsDiscount: number;
  needsAddress: boolean;
}
