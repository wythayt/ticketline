export interface CreateEventRequest {
  title: string;
  description: string | null;
  category: string;
  duration: number;
  OrganizationName: string;
}
