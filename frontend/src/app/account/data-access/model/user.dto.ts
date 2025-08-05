import {Role} from "./role";
import {AccountPreferenceDto} from "../../../account-preference/data-access/model/account-preference.dto";

export interface UserDto {
  name: string;
  photoUrl: string;
  aliasName: string;
  roles: Role[];
  accountPreference: AccountPreferenceDto;
}
