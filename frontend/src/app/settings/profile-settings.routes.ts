import { Routes } from "@angular/router";
import { MyProfileComponent } from "./feature/my-profile/my-profile.component";
import { UpdateAliasComponent } from "../accounts/feature/update-alias/update-alias.component";

export const PROFILE_SETTINGS_ROUTES: Routes = [
    { path: '', title: 'My profile', component: MyProfileComponent },
    { path: 'update-alias', title: 'Update alias', component: UpdateAliasComponent }
]