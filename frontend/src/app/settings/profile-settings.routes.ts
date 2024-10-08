import { Routes } from "@angular/router";
import { MyPersonComponent } from "./feature/my-person/my-person.component";
import { UpdateAliasComponent } from "../accounts/feature/update-alias/update-alias.component";

export const PROFILE_SETTINGS_ROUTES: Routes = [
    { path: '', title: 'My profile', component: MyPersonComponent },
    { path: 'update-alias', title: 'Update alias', component: UpdateAliasComponent }
]
