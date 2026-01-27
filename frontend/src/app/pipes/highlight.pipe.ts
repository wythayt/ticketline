import { Pipe, PipeTransform } from '@angular/core';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';

@Pipe({
  name: 'highlight',
  standalone: true
})
export class HighlightPipe implements PipeTransform {
  constructor(private sanitizer: DomSanitizer) {}

  transform(text: string | null | undefined, query: string | null | undefined): SafeHtml {
    const t = (text ?? '').toString();
    const q = (query ?? '').trim();

    if (!t || !q) {
      // Important: we return the escaped text so that random HTML is not rendered
      return this.sanitizer.bypassSecurityTrustHtml(this.escapeHtml(t));
    }

    const escapedText = this.escapeHtml(t);
    const escapedQuery = this.escapeRegExp(this.escapeHtml(q));

    const re = new RegExp(`(${escapedQuery})`, 'gi');
    const highlighted = escapedText.replace(re, '<mark class="hl">$1</mark>');

    return this.sanitizer.bypassSecurityTrustHtml(highlighted);
  }

  private escapeHtml(s: string): string {
    return s
      .replaceAll('&', '&amp;')
      .replaceAll('<', '&lt;')
      .replaceAll('>', '&gt;')
      .replaceAll('"', '&quot;')
      .replaceAll("'", '&#039;');
  }

  private escapeRegExp(s: string): string {
    return s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
  }
}
