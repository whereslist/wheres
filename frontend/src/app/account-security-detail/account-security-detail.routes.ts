import {Routes} from "@angular/router";
import {MySecurityInformationComponent} from "../setting/feature/my-security-information/my-security-information.component";
import {UpdateDateOfBirthComponent} from "./feature/update-date-of-birth/update-date-of-birth.component";
import {UpdateGenderComponent} from "./feature/update-gender/update-gender.component";
import {UpdatePinCodeComponent} from "./feature/update-pin-code/update-pin-code.component";
import {UpdateNationalityComponent} from "./feature/update-nationality/update-nationality.component";

export const ACCOUNT_SECURITY_DETAILS_SETTINGS_ROUTES: Routes = [
  {path: '', title: 'My security informations', component: MySecurityInformationComponent},
  {path: 'update-date-of-birth', title: 'Update date of birth', component: UpdateDateOfBirthComponent},
  {path: 'update-nationality', title: 'Update nationality', component: UpdateNationalityComponent},
  {path: 'update-gender', title: 'Update gender', component: UpdateGenderComponent},
  {path: 'update-pin-code', title: 'Update pin code', component: UpdatePinCodeComponent}
]
