import { Routes } from "@angular/router";
import { SettingsDetailComponent } from "./ui/settings-detail/settings-detail.component";
import { ACCOUNT_SETTINGS_ROUTES } from "./account-settings.routes";
import { PROFILE_SETTINGS_ROUTES } from "./profile-settings.routes";

export const SETTINGS_ROUTES: Routes = [
    { path: '', title: 'Settings', component: SettingsDetailComponent, children: ACCOUNT_SETTINGS_ROUTES },
    { path: 'my-account', title: 'My account', component: SettingsDetailComponent, children: ACCOUNT_SETTINGS_ROUTES },
    { path: 'my-profile', title: 'My profile', component: SettingsDetailComponent, children: PROFILE_SETTINGS_ROUTES }
]