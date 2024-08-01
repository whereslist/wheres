import { Routes } from "@angular/router";
import { MySecurityInformationComponent } from "./feature/my-security-information/my-security-information.component";
import { UpdateDateOfBirthComponent } from "../accounts/feature/update-date-of-birth/update-date-of-birth.component";
import { UpdateCountryIdNumberComponent } from "../accounts/feature/update-country-id-number/update-country-id-number.component";
import { UpdateGenderComponent } from "../accounts/feature/update-gender/update-gender.component";
import { UpdatePinCodeComponent } from "../accounts/feature/update-pin-code/update-pin-code.component";
import { UpdateNationalityComponent } from "../accounts/feature/update-nationality/update-nationality.component";

export const SECURITY_INFO_SETTINGS_ROUTES: Routes = [
    { path: '', title: 'My security informations', component: MySecurityInformationComponent },
    { path: 'update-date-of-birth', title: 'Update date of birth', component: UpdateDateOfBirthComponent },
    { path: 'update-nationality', title: 'Update nationality', component: UpdateNationalityComponent },
    { path: 'update-country-id-number', title: 'Update country id number', component: UpdateCountryIdNumberComponent },
    { path: 'update-gender', title: 'Update gender', component: UpdateGenderComponent },
    { path: 'update-pin-code', title: 'Update pin code', component: UpdatePinCodeComponent }
]