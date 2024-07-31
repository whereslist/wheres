import { Routes } from "@angular/router";
import { ProfileDetailComponent } from "../accounts/ui/profile-detail/profile-detail.component";
import { UpdateAliasComponent } from "../accounts/feature/update-alias/update-alias.component";

export const PROFILE_SETTINGS_ROUTES: Routes = [
    { path: '', title: 'My profile', component: ProfileDetailComponent },
    { path: 'update-alias', title: 'Update alias', component: UpdateAliasComponent }
]