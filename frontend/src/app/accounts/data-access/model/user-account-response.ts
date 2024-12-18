import {Role} from "../../../shared/data-access/model/role";

export interface UserAccountResponse {
  name: string;
  photoUrl: string;
  aliasName: string;
  roles: Role[];
}
