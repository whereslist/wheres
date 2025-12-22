import {Routes} from "@angular/router";
import {SettingsDetailComponent} from "./ui/settings-detail/settings-detail.component";
import {ACCOUNT_SETTINGS_ROUTES} from "../account/account-settings.routes";
import {PERSON_SETTINGS_ROUTES} from "../person/person-settings.routes";
import {ACCOUNT_SECURITY_DETAILS_SETTINGS_ROUTES} from "../account-security-detail/account-security-detail.routes";
import {FollowingListComponent} from "../follow/feature/following-list/following-list.component";
import {authGuard} from "../core/data-access/auth.guard";

export const SETTINGS_ROUTES: Routes = [
  {
    path: '',
    component: SettingsDetailComponent,
    children: [
      {
        path: '',
        redirectTo:
          'my-account',
        pathMatch: 'full'
      },
      {
        path: 'my-account',
        children: ACCOUNT_SETTINGS_ROUTES,
        data: {layout: 'settings'}
      },
      {
        path: 'my-profile',
        children: PERSON_SETTINGS_ROUTES,
        data: {layout: 'settings'}
      },
      {
        path: 'my-security',
        children: ACCOUNT_SECURITY_DETAILS_SETTINGS_ROUTES,
        data: {layout: 'settings'}
      },
      {
        path: 'following', title: 'Quem eu sigo', component: FollowingListComponent, canActivate: [authGuard],
        data: {layout: 'settings'}
      },
    ]
  }
];
