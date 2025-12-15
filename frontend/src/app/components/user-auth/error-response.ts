import {HttpErrorResponse} from "@angular/common/http";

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

export interface NormalizedHttpError {
  status: number;
  code?: ErrorCode;
  message: string;
  field?: string;
  fieldErrors?: Record<string, string[]>;
}

export function normalizeHttpError(err: HttpErrorResponse): NormalizedHttpError {
  const status = err?.status ?? 0;
  const fallback = httpStatusFallbackMessage(status);

  const raw = err?.error;

  if (raw && typeof raw === 'object' && !isBlob(raw)) {
    const code = (raw as any).code as ErrorCode | undefined;
    const message = (raw as any).message as string | undefined;
    const field = (raw as any).field as string | undefined;
    const fieldErrors = (raw as any).fieldErrors as Record<string, string[]> | undefined;

    return {
      status,
      code,
      message: message ?? fallback,
      field,
      fieldErrors
    };
  }

  if (typeof raw === 'string') {
    try {
      const parsed = JSON.parse(raw);
      return normalizeHttpError(new HttpErrorResponse({...err, error: parsed}));
    } catch {
      return { status, message: raw || fallback };
    }
  }

  return {status, message: fallback};
}

function httpStatusFallbackMessage(status: number): string {
  switch (status) {
    case 0: return 'Network error. Please check your connection.';
    case 400: return 'Invalid request.';
    case 401: return 'Incorrect email or password.';
    case 403: return 'You are not allowed to perform this action.';
    case 404: return 'Not found.';
    case 409: return 'A conflict occurred.';
    case 422: return 'Validation failed.';
    case 502: return 'External service is unavailable.';
    case 500:
    default: return 'A server error occurred. Please try again.';
  }
}

function isBlob(v: unknown): v is Blob {
  return typeof Blob !== 'undefined' && v instanceof Blob;
}
