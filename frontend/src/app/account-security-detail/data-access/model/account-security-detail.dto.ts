import {NationalityDto} from "../../../nationality/data-access/model/nationality.dto";
import {Gender} from "../../../account/data-access/model/gender.enum";

export interface AccountSecurityDetailDto {
  dateOfBirth: string;
  gender: Gender;
  nationality: NationalityDto;
}

