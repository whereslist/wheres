import {Routes} from "@angular/router";

import {UpdateUsernameComponent} from "./feature/update-username/update-username.component";
import {UpdatePasswordComponent} from "./feature/update-password/update-password.component";
import {MyAccountComponent} from "../setting/feature/my-account/my-account.component";
import {UpdateNameSurnameComponent} from "./feature/update-name-surname/update-name-surname.component";

export const ACCOUNT_SETTINGS_ROUTES: Routes = [
  {path: '', title: 'My account', component: MyAccountComponent},
  {path: 'update-name-surname', title: 'Update name and last name', component: UpdateNameSurnameComponent},
  {path: 'update-username', title: 'Update username', component: UpdateUsernameComponent},
  {path: 'update-password', title: 'Update password', component: UpdatePasswordComponent},
]
