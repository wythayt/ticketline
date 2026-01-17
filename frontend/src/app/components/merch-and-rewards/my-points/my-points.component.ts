import {Component, OnDestroy, OnInit} from '@angular/core';
import {ActivatedRoute, NavigationEnd, Router, RouterLink} from '@angular/router';
import {filter, Subject, takeUntil} from 'rxjs';
import {MerchService} from "../../../services/merch-and-rewards/merch.service";

type MerchTab = 'ALL' | 'MERCH' | 'REWARD';

@Component({
  selector: 'app-my-points',
  templateUrl: './my-points.component.html',
  imports: [RouterLink],
  styleUrls: ['./my-points.component.scss'],
  standalone: true,
})
export class MyPointsComponent implements OnInit, OnDestroy {
  points = 0;

  returnUrl = '/account';
  returnTab: MerchTab = 'ALL';
  returnVisible = 6;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private merchService: MerchService
  ) {
  }

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(p => {
      const ru = p.get('returnUrl');
      if (ru) this.returnUrl = ru;

      const t = p.get('tab');
      const v = p.get('visible');

      if (t === 'ALL' || t === 'MERCH' || t === 'REWARD') this.returnTab = t;
      if (v) this.returnVisible = Math.max(6, Number(v) || 6);
    });

    this.router.events
      .pipe(
        filter(e => e instanceof NavigationEnd),
        takeUntil(this.destroy$)
      )
      .subscribe(() => {
        if (this.router.url.startsWith('/my-points')) this.refreshPoints();
      });

    this.refreshPoints();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private refreshPoints(): void {
    this.merchService.getPoints().subscribe({
      next: (p) => (this.points = p),
      error: () => (this.points = 0),
    });
  }

  back(): void {
    if (this.returnUrl === '/merch') {
      this.router.navigate(['/merch'], {
        queryParams: this.merchLinkParams(),
      });
      return;
    }

    this.router.navigate([this.returnUrl], {
      queryParams: {points: this.points},
    });
  }

  merchLinkParams(): any {
    return {
      tab: this.returnTab,
      visible: this.returnVisible,
      points: this.points,
      returnUrl: this.returnUrl,
    };
  }
}
