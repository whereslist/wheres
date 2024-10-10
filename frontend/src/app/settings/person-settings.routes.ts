import {Routes} from "@angular/router";
import {MyPersonComponent} from "./feature/my-person/my-person.component";
import {UpdateAliasComponent} from "../accounts/feature/update-alias/update-alias.component";
import {UpdatePublicNameComponent} from "../accounts/feature/update-public-name/update-public-name.component";

export const PERSON_SETTINGS_ROUTES: Routes = [
  {path: '', title: 'My profile', component: MyPersonComponent},
  {path: 'update-name', title: 'Update name', component: UpdatePublicNameComponent},
  {path: 'update-alias', title: 'Update alias', component: UpdateAliasComponent}
]
