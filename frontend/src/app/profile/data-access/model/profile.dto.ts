export interface ProfileDto {
  name: string;
  description: string;
  photoUrl: string | null;
  isFavorite?: boolean;
}
