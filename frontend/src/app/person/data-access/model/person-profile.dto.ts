import {ProfileDto} from "../../../profile/data-access/profile.dto";

export interface PersonProfileDto {
  profile: ProfileDto;
  aliasName: string;
  createdAt: string;
  expiresAt: string;
}
