export interface FollowingDTO {
  aliasName: string;
  name: string;
  photoUrl: string | null;
  type: 'PERSON' | 'PLACE' | 'EVENT' | 'SERVICE_PROVIDER' | 'COMMUNITY';
  category: string;
}
