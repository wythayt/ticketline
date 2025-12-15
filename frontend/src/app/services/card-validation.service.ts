import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class CardValidationService {

  isValidCardNumber(value: string): boolean {
    if (!value) {
      return false;
    }

    const digits = value.replace(/\s+/g, '');

    // Только цифры
    if (!/^\d{13,19}$/.test(digits)) {
      return false;
    }

    let sum = 0;
    let alternate = false;

    for (let i = digits.length - 1; i >= 0; i--) {
      let n = Number(digits[i]);

      if (alternate) {
        n *= 2;
        if (n > 9) n -= 9;
      }

      sum += n;
      alternate = !alternate;
    }

    return sum % 10 === 0;
  }

  isValidExpiry(value: string): boolean {
    if (!/^\d{2}\/\d{2}$/.test(value)) {
      return false;
    }

    const [mm, yy] = value.split('/').map(Number);

    if (mm < 1 || mm > 12) {
      return false;
    }

    const now = new Date();
    const expiry = new Date(2000 + yy, mm, 0, 23, 59, 59);

    return expiry >= now;
  }

  isValidCvc(value: string): boolean {
    return /^[0-9]{3,4}$/.test(value);
  }
}
