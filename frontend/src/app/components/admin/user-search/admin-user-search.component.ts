import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { NotificationService } from '../../../core/notification.service';
import { AdminUserSearchResult } from '../../../dtos/admin/user-search-result';
import { AdminUserSearchService } from '../../../services/admin/admin-user-search.service';

type StatusFilter = 'ACTIVE' | 'INACTIVE' | 'LOCKED';

@Component({
  selector: 'app-admin-user-search',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatButtonModule],
  templateUrl: './admin-user-search.component.html',
  styleUrls: ['./admin-user-search.component.scss']
})
export class AdminUserSearchComponent implements OnInit {
  results: AdminUserSearchResult[] = [];
  loading = false;
  error: string | null = null;
  expandedIds = new Set<number>();
  resetProcessingIds = new Set<number>();
  lockProcessingIds = new Set<number>();

  page = 0;
  size = 8;
  hasMore = false;

  form = this.fb.group({
    emailLike: [''],
    role: [''],
    status: [''],
    showAll: [true]
  });

  roles = [
    { value: '', label: 'Role' },
    { value: 'ADMIN', label: 'Admin' },
    { value: 'CUSTOMER', label: 'Customer' }
  ];

  statuses: { value: '' | StatusFilter; label: string }[] = [
    { value: '', label: 'Status' },
    { value: 'ACTIVE', label: 'Active' },
    { value: 'INACTIVE', label: 'Inactive' },
    { value: 'LOCKED', label: 'Locked' }
  ];

  constructor(
    private readonly fb: FormBuilder,
    private readonly api: AdminUserSearchService,
    private readonly notify: NotificationService
  ) {}

  ngOnInit(): void {
    this.runSearch();
  }

  submit(): void {
    this.page = 0;
    this.runSearch();
  }

  resetFilters(): void {
    this.form.patchValue({
      emailLike: '',
      role: '',
      status: '',
      showAll: true
    });
    this.submit();
  }

  setRole(value: string): void {
    this.form.patchValue({ role: value });
    this.submit();
  }

  setStatus(value: string): void {
    this.form.patchValue({ status: value });
    this.submit();
  }

  previousPage(): void {
    if (this.page === 0 || this.loading) return;
    this.page -= 1;
    this.runSearch();
  }

  nextPage(): void {
    if (!this.hasMore || this.loading) return;
    this.page += 1;
    this.runSearch();
  }

  toggleLock(user: AdminUserSearchResult): void {
    if (this.loading) return;
    if (user.locked) {
      this.notify.info('Locked accounts can only be unlocked via user unlock requests.');
      return;
    }
    if (this.lockProcessingIds.has(user.id)) return;
    this.lockProcessingIds.add(user.id);
    this.api.lockUser(user.id).subscribe({
      next: () => {
        user.locked = true;
        this.lockProcessingIds.delete(user.id);
        this.notify.success('User locked.');
      },
      error: () => {
        this.lockProcessingIds.delete(user.id);
        this.notify.error('Could not update lock status.');
      }
    });
  }

  resetPassword(user: AdminUserSearchResult): void {
    if (user.locked) {
      this.notify.info('Locked accounts can only be unlocked by submitting an unlock request.');
      this.notify.info('Password cannot be reset for locked users.');
      return;
    }
    if (this.resetProcessingIds.has(user.id)) return;
    this.resetProcessingIds.add(user.id);
    this.api.resetPassword(user.id).subscribe({
      next: () => {
        this.resetProcessingIds.delete(user.id);
        this.notify.success('Password reset email sent.');
      },
      error: () => {
        this.resetProcessingIds.delete(user.id);
        this.notify.error('Could not send reset email.');
      }
    });
  }

  isResetting(user: AdminUserSearchResult): boolean {
    return this.resetProcessingIds.has(user.id);
  }

  isLocking(user: AdminUserSearchResult): boolean {
    return this.lockProcessingIds.has(user.id);
  }

  toggleDetails(user: AdminUserSearchResult): void {
    if (this.expandedIds.has(user.id)) {
      this.expandedIds.delete(user.id);
    } else {
      this.expandedIds.add(user.id);
    }
  }

  isExpanded(user: AdminUserSearchResult): boolean {
    return this.expandedIds.has(user.id);
  }

  get showEmptyState(): boolean {
    const { emailLike, role, status, showAll } = this.form.getRawValue();
    const hasFilters = Boolean(emailLike || role || status);
    return !showAll && !hasFilters && !this.loading;
  }

  private runSearch(): void {
    const { emailLike, role, status, showAll } = this.form.getRawValue();
    const hasFilters = Boolean(emailLike || role || status);
    if (!showAll && !hasFilters) {
      this.results = [];
      this.hasMore = false;
      this.error = null;
      return;
    }

    this.loading = true;
    this.error = null;

    const params = {
      emailLike: emailLike ?? undefined,
      role: role ?? undefined,
      status: status ?? undefined,
      showAll: showAll ?? false,
      page: this.page,
      size: this.size
    };

    this.api.search(params).subscribe({
      next: (results) => {
        this.results = results ?? [];
        this.hasMore = this.results.length === this.size;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.error = 'Could not load users. Try again.';
      }
    });
  }

  highlightMatch(value: string | null | undefined): string {
    const text = value ?? '';
    const query = (this.form.getRawValue().emailLike ?? '').trim();
    if (!query) {
      return this.escapeHtml(text);
    }
    const escapedQuery = query.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
    const regex = new RegExp(escapedQuery, 'gi');
    return this.escapeHtml(text).replace(regex, (match) => `<span class="text-highlight">${match}</span>`);
  }

  private escapeHtml(value: string): string {
    return value.replace(/[&<>"']/g, (char) => {
      const map: Record<string, string> = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
      };
      return map[char] ?? char;
    });
  }
}
