import {AccountSecurityDetailDto} from "../../../account-security-detail/data-access/model/account-security-detail.dto";
import {AccountPreferenceDto} from "../../../account-preference/data-access/model/account-preference.dto";

export interface AccountDto {
	username: string;
	firstName: string;
	lastName: string;
  accountSecurityDetail: AccountSecurityDetailDto;
	accountPreference: AccountPreferenceDto
	isEnabled: boolean;
}
