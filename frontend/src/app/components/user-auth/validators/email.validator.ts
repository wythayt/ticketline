import {AbstractControl, ValidationErrors} from '@angular/forms';
import * as validator from 'validator';

const EMAIL_OPTS: validator.IsEmailOptions = {
  require_tld: true,
  allow_ip_domain: false,
  allow_display_name: false,
  allow_utf8_local_part: true,
};

export function emailValidator(control: AbstractControl): ValidationErrors | null {
  const raw = String(control.value ?? '').trim();
  if (!raw) return null;

  if (/[<>"]/.test(raw)) return {emailDisplayNameNotAllowed: true};

  const at = raw.indexOf('@');
  if (at === -1) return {emailMissingAt: true};

  const local = raw.slice(0, at);
  const domain = raw.slice(at + 1);

  if (!local) return {emailMissingLocal: true};
  if (!domain) return {emailMissingDomain: true};

  if (/\s/.test(raw)) return {emailHasSpaces: true};
  if (local.startsWith('.') || local.endsWith('.')) return {emailDotAtEdgeLocal: true};
  if (local.includes('..')) return {emailDoubleDotLocal: true};
  if (/^\[([^\]]+)\]$/.test(domain)) return {emailIpDomainNotAllowed: true};
  if (domain.includes('..')) return {emailDoubleDotDomain: true};
  if (domain.startsWith('-') || domain.endsWith('-')) return {emailHyphenAtEdgeDomain: true};

  const labels = domain.split('.');
  if (labels.length < 2 || !labels[labels.length - 1]) return {emailMissingTld: true};

  return validator.isEmail(raw, EMAIL_OPTS) ? null : {emailInvalid: true};
}
