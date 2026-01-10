export interface UnlockRequestCreateDto {
  email: string;
}

export interface UnlockRequestDto {
  id: number;
  userId: number;
  email: string;
  status: 'OPEN' | 'RESOLVED';
  createdAt: string;
  resolvedAt?: string;
  resolvedBy?: string;
  userLockReason: string;
  userLockTimestamp?: string;
  userLastLoginAt?: string;
  userCreatedAt: string;
  userUpdatedAt?: string;
}

export interface UnlockResponseDto {
  id: number;
  message: string;
}
