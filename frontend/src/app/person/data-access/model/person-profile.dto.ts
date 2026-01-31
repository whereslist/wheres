import {ProfileDto} from "../../../profile/data-access/model/profile.dto";

export interface PersonProfileDto {
  profile: ProfileDto;
  aliasName: string;
  createdAt: string;
  expiresAt: string;
  isFollowing: boolean;
  followersCount: number;
  followingCount: number;
}
