export interface NewsSummaryDto {
  id: string;
  title: string;
  imageUrl: string;
  publicationDate: string; // ISO string or date string
  summary: string;
  isRead: boolean;
}
