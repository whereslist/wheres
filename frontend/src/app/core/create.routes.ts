import { Routes } from "@angular/router";
import { CreateComponent } from "./ui/create/create.component";
import { NewPlaceComponent } from "../places/feature/new-place/new-place.component";

export const CREATE_ROUTES: Routes = [
    { path: '', title: 'Create', component: CreateComponent },
    { path: 'new-place', title: 'New place', component: NewPlaceComponent }
]
