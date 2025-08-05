import {UserDto} from "../../../account/data-access/model/user.dto";

export interface AuthenticationStatusDto {
  isAuthenticated: boolean;
  user: UserDto;
}
