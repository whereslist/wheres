import { Routes } from "@angular/router";
import { MyPersonComponent } from "../setting/feature/my-person/my-person.component";
import { UpdateAliasNameComponent } from "./feature/update-alias-name/update-alias-name.component";
import { UpdatePublicNameComponent } from "./feature/update-public-name/update-public-name.component";
import { UpdateDescriptionComponent } from "./feature/update-description/update-description.component";
import { UpdateMePageComponent } from './feature/update-me-page/update-me-page.component';

export const PERSON_SETTINGS_ROUTES: Routes = [
  { path: '', title: 'My profile', component: MyPersonComponent },
  { path: 'update-name', title: 'Update name', component: UpdatePublicNameComponent },
  { path: 'update-description', title: 'Update description', component: UpdateDescriptionComponent },
  { path: 'update-alias-name', title: 'Update alias', component: UpdateAliasNameComponent },
  { path: 'update-me-page', title: 'Update /me page', component: UpdateMePageComponent }
]
