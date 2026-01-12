import { Component, OnInit } from '@angular/core';
import { AdminUnlockRequestService } from '../../../services/admin/admin-resolve-issue.service';
import { UnlockRequestDto } from '../../../dtos/unlock-request';
import {NotificationService} from "../../../core/notification.service";
import {normalizeHttpError} from "../../user-auth";
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';



@Component({
  selector: 'app-admin-resolve-issue',
  templateUrl: './admin-resolve-issue.component.html',
  styleUrls: ['./admin-resolve-issue.component.scss'],
  standalone: true,
  imports: [CommonModule]
})
export class AdminResolveIssueComponent implements OnInit{
  loading = false;
  issues: UnlockRequestDto[] = [];

  constructor(
    private adminUnlockRequests: AdminUnlockRequestService,
    private notify: NotificationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;

    this.adminUnlockRequests.list().subscribe({
      next: (data) => {
        this.issues = data;
        this.loading = false;
      },
      error: (rawErr) => {
        this.loading = false;
        const err = normalizeHttpError(rawErr);
        this.notify.error(err.message ?? 'Failed to load issues');
      }
    });
  }

  trackById(_: number, item: UnlockRequestDto): number {
    return item.id;
  }

  openInfo(issue: UnlockRequestDto): void {
    console.log('clicked', issue.id);
    this.router.navigate(['/admin/resolve-issue', issue.id]);
  }
}
