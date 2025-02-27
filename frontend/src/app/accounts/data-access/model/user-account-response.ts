import {Role} from "../../../shared/data-access/model/role";
import {AccountPreference} from "./account-preference";

export interface UserAccountResponse {
  name: string;
  photoUrl: string;
  aliasName: string;
  roles: Role[];
  accountPreference: AccountPreference;
}
