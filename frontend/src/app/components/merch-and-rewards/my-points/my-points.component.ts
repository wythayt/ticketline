import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';

type MerchTab = 'ALL' | 'MERCH' | 'REWARD';

@Component({
  selector: 'app-my-points',
  templateUrl: './my-points.component.html',
  imports: [
    RouterLink
  ],
  styleUrls: ['./my-points.component.scss']
})
export class MyPointsComponent implements OnInit {
  points = 0;
  returnTab: MerchTab = 'ALL';
  returnVisible = 6;

  constructor(private route: ActivatedRoute, private router: Router) {
  }

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(p => {
      const t = p.get('tab');
      const v = p.get('visible');
      const pts = p.get('points');

      if (t === 'ALL' || t === 'MERCH' || t === 'REWARD') this.returnTab = t;
      if (v) this.returnVisible = Math.max(6, Number(v) || 6);
      if (pts !== null) this.points = Number(pts) || 0;
    });
  }

  back(): void {
    this.router.navigate(['/merch'], {
      queryParams: {tab: this.returnTab, visible: this.returnVisible, points: this.points}
    });
  }

  merchLinkParams(): any {
    return {tab: this.returnTab, visible: this.returnVisible, points: this.points};
  }
}
