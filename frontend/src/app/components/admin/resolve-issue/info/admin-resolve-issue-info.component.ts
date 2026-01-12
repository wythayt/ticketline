import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { AdminUnlockRequestService } from '../../../../services/admin/admin-resolve-issue.service';
import { UnlockRequestDto } from '../../../../dtos/unlock-request';
import {NotificationService} from "../../../../core/notification.service";
import {normalizeHttpError} from "../../../user-auth";
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-admin-resolve-issue-info',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './admin-resolve-issue-info.component.html',
  styleUrls: ['./admin-resolve-issue-info.component.scss']
})
export class AdminResolveIssueInfoComponent implements OnInit {

  loading = false;
  dto?: UnlockRequestDto;
  issueId!: number;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private api: AdminUnlockRequestService,
    private notify: NotificationService
  ) {}

  ngOnInit(): void {
    this.issueId = Number(this.route.snapshot.paramMap.get('id'));
    this.load();
  }

  load(): void {
    this.loading = true;

    this.api.getById(this.issueId).subscribe({
      next: (dto) => {
        this.dto = dto;
        this.loading = false;
      },
      error: (rawErr) => {
        this.loading = false;
        const err = normalizeHttpError(rawErr);
        this.notify.error(err.message ?? 'Issue not found');
        this.router.navigate(['/admin/resolve-issue']);
      }
    });
  }


  resolve(): void {
    // TODO: backend resolve
    console.log('RESOLVE', this.issueId);
  }
}
