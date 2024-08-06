import { Routes } from "@angular/router";
import { MyPlacesComponent } from "./feature/my-places/my-places.component";
import { CreationDetailComponent } from "./ui/creation-detail/creation-detail.component";

export const CREATION_ROUTES: Routes = [
    { path: '', title: 'My creations', component: CreationDetailComponent },
    { path: 'places', title: 'Places', component: MyPlacesComponent }
];