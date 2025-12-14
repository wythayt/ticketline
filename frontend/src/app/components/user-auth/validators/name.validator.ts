import {AbstractControl, ValidationErrors} from '@angular/forms';

export function nameValidator(control: AbstractControl): ValidationErrors | null {
  const raw = String(control.value ?? '').trim();
  if (!raw) return null;

  if (control.value && control.value !== raw) {
    return {nameHasEdgeSpaces: true};
  }

  if (raw.length < 2) return {nameTooShort: true};

  const regex = /^[A-Za-zÀ-ÖØ-öø-ÿ' -]+$/;
  if (!regex.test(raw)) return {nameInvalidChars: true};

  if (/ {2,}/.test(raw)) return {nameDoubleSpace: true};
  if (/--/.test(raw)) return {nameDoubleHyphen: true};
  if (/''/.test(raw)) return {nameDoubleApostrophe: true};

  return null;
}
