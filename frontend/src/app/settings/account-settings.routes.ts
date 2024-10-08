import {Routes} from "@angular/router";

import {UpdateUsernameComponent} from "../accounts/feature/update-username/update-username.component";
import {UpdatePasswordComponent} from "../accounts/feature/update-password/update-password.component";
import {MyAccountComponent} from "./feature/my-account/my-account.component";
import {UpdateNameSurnameComponent} from "../accounts/feature/update-name-surname/update-name-surname.component";

export const ACCOUNT_SETTINGS_ROUTES: Routes = [
  {path: '', title: 'My account', component: MyAccountComponent},
  {path: 'update-name-surname', title: 'Update name and last name', component: UpdateNameSurnameComponent},
  {path: 'update-username', title: 'Update username', component: UpdateUsernameComponent},
  {path: 'update-password', title: 'Update password', component: UpdatePasswordComponent},
]
