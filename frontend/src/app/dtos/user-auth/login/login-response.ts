export interface LoginResponse {
  /** required */ token: string;
  /** optional  */ expiresAt?: string;
  roles?: string[];
}
