import {Routes} from "@angular/router";
import {SettingsDetailComponent} from "./ui/settings-detail/settings-detail.component";
import {ACCOUNT_SETTINGS_ROUTES} from "./account-settings.routes";
import {PERSON_SETTINGS_ROUTES} from "./person-settings.routes";
import {SECURITY_INFO_SETTINGS_ROUTES} from "./security-settings.routes";

export const SETTINGS_ROUTES: Routes = [
  {
    path: '',
    component: SettingsDetailComponent,
    children: [
      {path: '', redirectTo: 'my-account', pathMatch: 'full'},
      {path: 'my-account', children: ACCOUNT_SETTINGS_ROUTES, data: {isLoggedInRequired: true}},
      {path: 'my-profile', children: PERSON_SETTINGS_ROUTES, data: {isLoggedInRequired: true}},
      {path: 'my-security', children: SECURITY_INFO_SETTINGS_ROUTES, data: {isLoggedInRequired: true}}
    ]
  }
];
