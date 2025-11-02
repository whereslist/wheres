export interface ReviewResponseDto {
  id: string;
  note: number;
  comment: string;
  createdAt: string;
  updatedAt: string;
  reviewer: {
    id: string;
    firstName: string;
    lastName: string;
    avatarUrl: string | null;
  };
}
