import { Routes } from "@angular/router";
import { MyPlacesComponent } from "./feature/my-places/my-places.component";
import { MyEventsComponent } from "./feature/my-events/my-events.component";
import { CreationDetailComponent } from "./ui/creation-detail/creation-detail.component";
import { UpdatePlaceComponent } from "./feature/update-place/update-place.component";
import { UpdateEventComponent } from "./feature/update-event/update-event.component";
import { MyProductsComponent } from "./feature/my-products/my-products.component";
import { ProductEditComponent } from "../product/feature/product-edit/product-edit.component";

export const CREATION_ROUTES: Routes = [
  { path: '', title: 'My creations', component: CreationDetailComponent, data: { layout: 'main' } },
  { path: 'places', title: 'Places', component: MyPlacesComponent, data: { layout: 'main' } },
  { path: 'places/:id', title: 'Edit place', component: UpdatePlaceComponent, data: { layout: 'main' } },
  { path: 'events', title: 'Events', component: MyEventsComponent, data: { layout: 'main' } },
  { path: 'events/:id', title: 'Edit event', component: UpdateEventComponent, data: { layout: 'main' } },
  { path: 'products', title: 'Products', component: MyProductsComponent, data: { layout: 'main' } },
  { path: 'products/:slug', title: 'Edit product', component: ProductEditComponent, data: { layout: 'main' } },
];
