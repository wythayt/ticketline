export interface UnlockRequestCreateDto {
  email: string;
}

export interface UnlockRequestDto {
  id: number;
  userId: number;
  email: string;
  status: 'OPEN' | 'RESOLVED';
  createdAt: string;
  resolvedAt?: string | null;
  resolvedBy?: string | null;

  userLockReason?: string | null;
  userLockTimestamp?: string | null;
  userLastLoginAt?: string | null;
  userCreatedAt: string;
  userUpdatedAt?: string | null;
}

export interface UnlockResponseDto {
  id: number;
  message: string;
}
