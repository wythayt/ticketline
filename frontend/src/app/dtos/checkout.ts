export interface CheckoutDto {
  checkoutId: number;
  status: 'ACTIVE' | 'EXPIRED' | 'COMPLETED';
  expiresAt: string;
  secondsLeft: number;
  totalPrice: number;
}
