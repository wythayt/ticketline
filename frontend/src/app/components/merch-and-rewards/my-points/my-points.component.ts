import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';

type MerchTab = 'ALL' | 'MERCH' | 'REWARD';

@Component({
  selector: 'app-my-points',
  templateUrl: './my-points.component.html',
  imports: [RouterLink],
  styleUrls: ['./my-points.component.scss'],
  standalone: true,
})
export class MyPointsComponent implements OnInit {
  points = 0;

  returnUrl = '/account';

  returnTab: MerchTab = 'ALL';
  returnVisible = 6;

  constructor(private route: ActivatedRoute, private router: Router) {
  }

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(p => {
      const pts = p.get('points');
      if (pts !== null) this.points = Number(pts) || 0;

      const ru = p.get('returnUrl');
      if (ru) this.returnUrl = ru;

      const t = p.get('tab');
      const v = p.get('visible');

      if (t === 'ALL' || t === 'MERCH' || t === 'REWARD') this.returnTab = t;
      if (v) this.returnVisible = Math.max(6, Number(v) || 6);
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
