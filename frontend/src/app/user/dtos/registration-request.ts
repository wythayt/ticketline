export interface RegistrationRequest {
  /** required */ firstName: string;
  /** required */ lastName: string;
  /** required */ email: string;
  /** optional  */ phone?: string;
  /** required */ password: string;
}
