import { Routes } from "@angular/router";
import { CreateComponent } from "./ui/create/create.component";
import { CreatePlaceComponent } from "../place/feature/create-place/create-place.component";

export const CREATE_ROUTES: Routes = [
    { path: '', title: 'Create', component: CreateComponent, data: {isLoggedInRequired: true, layout: 'main'}
    },
    { path: 'place', title: 'New place', component: CreatePlaceComponent, data: {isLoggedInRequired: true, layout: 'main'}
    }
]
