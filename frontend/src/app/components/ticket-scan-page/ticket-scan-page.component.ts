import { Component, computed, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { TicketScanApiService } from '../../services/ticket-scan-api.service';
import { toSignal } from '@angular/core/rxjs-interop';
import { switchMap } from 'rxjs/operators';
import { of } from 'rxjs';

@Component({
  selector: 'app-ticket-scan-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './ticket-scan-page.component.html',
  styleUrls: ['./ticket-scan-page.component.scss'],
})
export class TicketScanPageComponent {
  private route = inject(ActivatedRoute);
  private api = inject(TicketScanApiService);

  ticketNumber = toSignal(
    this.route.paramMap.pipe(
      switchMap(pm => of(pm.get('ticketNumber') ?? ''))
    ),
    { initialValue: '' }
  );

  view = toSignal(
    this.route.paramMap.pipe(
      switchMap(pm => {
        const num = pm.get('ticketNumber');
        if (!num) return of(null);
        return this.api.getScanView(num);
      })
    ),
    { initialValue: null }
  );

  isMissingTicketNumber = computed(() => !this.ticketNumber()?.trim());
}
