export type ErrorCode =
  | 'VALIDATION_FAILED'
  | 'AUTH_FAILED'
  | 'EMAIL_EXISTS'
  | 'NOT_FOUND'
  | 'INTERNAL_ERROR';

export interface ErrorResponse {
  /** required */ code: ErrorCode;
  /** required */ message: string;
  /** optional single-field validation error */ field?: string;
  /** optional multi-field validation errors */ fieldErrors?: Record<string, string[]>;
}
