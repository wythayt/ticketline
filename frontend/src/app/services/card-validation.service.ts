import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class CardValidationService {

  isValidCardNumber(value: string): boolean {
    if (!value) return false;

    const digits = value.replace(/\s+/g, '');

    if (!/^\d{16}$/.test(digits)) return false;

    if (!this.isVisa(digits) && !this.isMasterCard(digits)) {
      return false;
    }

    return this.luhnCheck(digits);
  }

  private isVisa(num: string): boolean {
    return num.startsWith('4');
  }

  private isMasterCard(num: string): boolean {
    const firstTwo = Number(num.slice(0, 2));
    const firstFour = Number(num.slice(0, 4));

    return (
      (firstTwo >= 51 && firstTwo <= 55) ||
      (firstFour >= 2221 && firstFour <= 2720)
    );
  }

  private luhnCheck(num: string): boolean {
    let sum = 0;
    let alt = false;

    for (let i = num.length - 1; i >= 0; i--) {
      let n = Number(num[i]);

      if (alt) {
        n *= 2;
        if (n > 9) n -= 9;
      }

      sum += n;
      alt = !alt;
    }

    return sum % 10 === 0;
  }

  isValidExpiry(value: string): boolean {
    if (!/^\d{2}\/\d{2}$/.test(value)) return false;

    const [mm, yy] = value.split('/').map(Number);
    if (mm < 1 || mm > 12) return false;

    const now = new Date();
    const currentYear = now.getFullYear() % 100;
    const currentMonth = now.getMonth() + 1;

    if (yy < currentYear) return false;
    if (yy === currentYear && mm < currentMonth) return false;

    return true;
  }

  isValidCvc(value: string): boolean {
    return /^\d{3}$/.test(value);
  }
}
