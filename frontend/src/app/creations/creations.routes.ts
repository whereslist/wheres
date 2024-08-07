import { Routes } from "@angular/router";
import { MyPlacesComponent } from "./feature/my-places/my-places.component";
import { CreationDetailComponent } from "./ui/creation-detail/creation-detail.component";
import { PlacesEditComponent } from "./feature/places-edit/places-edit.component";

export const CREATION_ROUTES: Routes = [
    { path: '', title: 'My creations', component: CreationDetailComponent },
    { path: 'places', title: 'Places', component: MyPlacesComponent },
    { path: 'places/:id', title: 'Edit place', component: PlacesEditComponent }
];