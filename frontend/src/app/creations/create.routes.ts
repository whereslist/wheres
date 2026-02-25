import { Routes } from "@angular/router";
import { CreateComponent } from "./ui/create/create.component";
import { CreatePlaceComponent } from "../place/feature/create-place/create-place.component";
import { CreateEventComponent } from "../event/feature/create-event/create-event.component";
import { ProductCreateComponent } from "../product/feature/product-create/product-create.component";

export const CREATE_ROUTES: Routes = [
  {
    path: '', title: 'Create', component: CreateComponent,
    data: { layout: 'main' }
  },
  {
    path: 'place', title: 'New place', component: CreatePlaceComponent,
    data: { layout: 'main' }
  },
  {
    path: 'event', title: 'New event', component: CreateEventComponent,
    data: { layout: 'main' }
  },
  {
    path: 'product', title: 'New product', component: ProductCreateComponent,
    data: { layout: 'main' }
  }
]
