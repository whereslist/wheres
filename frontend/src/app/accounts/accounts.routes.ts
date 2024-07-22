import { Routes } from "@angular/router";

import { UpdateUsernameComponent } from "./feature/update-username/update-username.component";
import { UpdatePasswordComponent } from "./feature/update-password/update-password.component";
import { SecurityInformationFormComponent } from "./feature/security-information-form/security-information-form.component";
import { AccountDetailComponent } from "./ui/account-detail/account-detail.component";
import { UpdatePinCodeComponent } from "./feature/update-pin-code/update-pin-code.component";
import { UpdateDateOfBirthComponent } from "./feature/update-date-of-birth/update-date-of-birth.component";
import { UpdateCountryIdNumberComponent } from "./feature/update-country-id-number/update-country-id-number.component";
import { UpdateNationalityComponent } from "./feature/update-nationality/update-nationality.component";
import { UpdateAliasComponent } from "./feature/update-alias/update-alias.component";
import { UpdateGenderComponent } from "./feature/update-gender/update-gender.component";

export const ACCOUNT_ROUTES: Routes = [
    { path: '', title: 'My account', component: AccountDetailComponent },
    { path: 'security-information', title: 'Security information', component: SecurityInformationFormComponent },
    { path: 'update-username', title: 'Update username', component: UpdateUsernameComponent },
    { path: 'update-password', title: 'Update password', component: UpdatePasswordComponent },
    { path: 'update-date-of-birth', title: 'Update date of birth', component: UpdateDateOfBirthComponent },
    { path: 'update-nationality', title: 'Update nationality', component: UpdateNationalityComponent },
    { path: 'update-country-id-number', title: 'Update country id number', component: UpdateCountryIdNumberComponent },
    { path: 'update-gender', title: 'Update gender', component: UpdateGenderComponent },
    { path: 'update-pin-code', title: 'Update pin code', component: UpdatePinCodeComponent },
    { path: 'update-alias', title: 'Update alias', component: UpdateAliasComponent }
]