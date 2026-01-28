export interface NewsSummaryDto {
  id: number;
  title: string;
  imageUrl: string;
  publicationDate: string; // ISO string or date string
  summary: string;
  read: boolean;
}
