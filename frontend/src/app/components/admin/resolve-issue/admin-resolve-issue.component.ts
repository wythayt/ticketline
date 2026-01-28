import { Component, OnInit } from '@angular/core';
import { AdminUnlockRequestService } from '../../../services/admin/admin-resolve-issue.service';
import { UnlockRequestDto } from '../../../dtos/unlock-request';
import {NotificationService} from "../../../core/notification.service";
import {normalizeHttpError} from "../../user-auth";
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { UserAuthService } from '../../../services/user-auth/user-auth.service';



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
  resolvingId: number | null = null;
  page = 0;
  size = 6;
  total = 0;
  hasMore = false;
  filter: 'ALL' | 'RESOLVED' | 'RESOLVED_BY_ME' | 'UNRESOLVED' = 'ALL';
  sort: 'NEWEST' | 'OLDEST' = 'NEWEST';

  constructor(
    private api: AdminUnlockRequestService,
    private notify: NotificationService,
    private router: Router,
    public auth: UserAuthService
  ) {}

  ngOnInit(): void {
    this.loadPage(0);
  }

  loadPage(page: number): void {
    this.loading = true;
    const status = this.filter === 'RESOLVED'
      ? 'RESOLVED'
      : this.filter === 'UNRESOLVED'
        ? 'OPEN'
        : this.filter === 'RESOLVED_BY_ME'
          ? 'RESOLVED'
          : undefined;
    const resolvedBy = this.filter === 'RESOLVED_BY_ME' ? (this.auth.getEmail() ?? undefined) : undefined;

    this.api.list(page, this.size, status, resolvedBy, this.sort).subscribe({
      next: (response) => {
        this.issues = response.body ?? [];
        const totalHeader = response.headers.get('X-Total-Count');
        this.total = totalHeader ? Number(totalHeader) : this.issues.length;
        this.hasMore = (page + 1) * this.size < this.total;
        this.page = page;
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

  resolveIssue(issue: UnlockRequestDto): void {
    if (issue.status === 'RESOLVED') {
      this.notify.info('Issue is already resolved.');
      return;
    }
    if (this.resolvingId === issue.id) return;

    this.resolvingId = issue.id;

    this.api.resolve(issue.id).subscribe({
      next: () => {
        this.resolvingId = null;
        this.notify.success('User unlocked and reset email sent');
        this.loadPage(this.page);
      },
      error: (rawErr) => {
        this.resolvingId = null;
        this.notify.error('Failed to resolve issue');
      }
    });
  }

  setFilter(filter: 'ALL' | 'RESOLVED' | 'RESOLVED_BY_ME' | 'UNRESOLVED'): void {
    this.filter = filter;
    this.loadPage(0);
  }

  toggleSort(): void {
    this.sort = this.sort === 'NEWEST' ? 'OLDEST' : 'NEWEST';
    this.loadPage(0);
  }

  previousPage(): void {
    if (this.page === 0 || this.loading) return;
    this.loadPage(this.page - 1);
  }

  nextPage(): void {
    if (!this.hasMore || this.loading) return;
    this.loadPage(this.page + 1);
  }
}
