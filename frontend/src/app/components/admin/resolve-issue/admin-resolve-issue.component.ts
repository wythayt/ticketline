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
  filter: 'ALL' | 'RESOLVED' | 'RESOLVED_BY_ME' | 'UNRESOLVED' = 'ALL';
  sort: 'NEWEST' | 'OLDEST' = 'NEWEST';

  constructor(
    private api: AdminUnlockRequestService,
    private notify: NotificationService,
    private router: Router,
    public auth: UserAuthService
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;

    this.api.list().subscribe({
      next: (data) => {
        this.issues = data ?? [];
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
        issue.status = 'RESOLVED';
        issue.resolvedBy = this.auth.getEmail() ?? issue.resolvedBy ?? null;

        this.resolvingId = null;
        this.notify.success('User unlocked and reset email sent');
      },
      error: (rawErr) => {
        this.resolvingId = null;
        this.notify.error('Failed to resolve issue');
      }
    });
  }

  setFilter(filter: 'ALL' | 'RESOLVED' | 'RESOLVED_BY_ME' | 'UNRESOLVED'): void {
    this.filter = filter;
    this.page = 0;
  }

  setSort(sort: 'NEWEST' | 'OLDEST'): void {
    this.sort = sort;
    this.page = 0;
  }

  toggleSort(): void {
    this.sort = this.sort === 'NEWEST' ? 'OLDEST' : 'NEWEST';
    this.page = 0;
  }

  previousPage(): void {
    if (this.page === 0 || this.loading) return;
    this.page -= 1;
  }

  nextPage(): void {
    if (!this.hasMore || this.loading) return;
    this.page += 1;
  }

  get filteredIssues(): UnlockRequestDto[] {
    const email = (this.auth.getEmail() ?? '').toLowerCase();
    const filtered = this.issues.filter(issue => {
      if (this.filter === 'RESOLVED') {
        return issue.status === 'RESOLVED';
      }
      if (this.filter === 'UNRESOLVED') {
        return issue.status !== 'RESOLVED';
      }
      if (this.filter === 'RESOLVED_BY_ME') {
        return issue.status === 'RESOLVED'
          && (issue.resolvedBy ?? '').toLowerCase() === email;
      }
      return true;
    });
    return [...filtered].sort((a, b) => {
      const aTime = a.createdAt ? new Date(a.createdAt).getTime() : 0;
      const bTime = b.createdAt ? new Date(b.createdAt).getTime() : 0;
      return this.sort === 'NEWEST' ? bTime - aTime : aTime - bTime;
    });
  }

  get pagedIssues(): UnlockRequestDto[] {
    const start = this.page * this.size;
    return this.filteredIssues.slice(start, start + this.size);
  }

  get hasMore(): boolean {
    return (this.page + 1) * this.size < this.filteredIssues.length;
  }
}
