export interface AdminUserSearchResult {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  role: string;
  locked: boolean;
  active: boolean;
  lastLoginAt?: string | null;
  createdAt?: string | null;
  lockTimestamp?: string | null;
  lockReason?: string | null;
}
