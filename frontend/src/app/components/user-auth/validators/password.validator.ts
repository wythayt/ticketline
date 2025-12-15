import {AbstractControl, ValidationErrors} from '@angular/forms';

export function passwordValidator(control: AbstractControl): ValidationErrors | null {
  const raw = String(control.value ?? '');

  if (!raw) return null;

  if (/\s/.test(raw)) return {passwordHasSpaces: true};
  if (raw.length < 8) return {passwordTooShort: true};
  if (!/[a-z]/.test(raw)) return {passwordMissingLower: true};
  if (!/[A-Z]/.test(raw)) return {passwordMissingUpper: true};
  if (!/\d/.test(raw)) return {passwordMissingDigit: true};
  if (!/[@$!%*?&]/.test(raw)) return {passwordMissingSpecial: true};

  if (!/^[A-Za-z\d@$!%*?&]+$/.test(raw)) return {passwordInvalidChars: true};

  return null;
}
