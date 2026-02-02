import {Routes} from "@angular/router";
import {MyPlacesComponent} from "./feature/my-places/my-places.component";
import {MyEventsComponent} from "./feature/my-events/my-events.component";
import {CreationDetailComponent} from "./ui/creation-detail/creation-detail.component";
import {UpdatePlaceComponent} from "./feature/update-place/update-place.component";
import {UpdateEventComponent} from "./feature/update-event/update-event.component";

export const CREATION_ROUTES: Routes = [
  {path: '', title: 'My creations', component: CreationDetailComponent},
  {path: 'places', title: 'Places', component: MyPlacesComponent},
  {path: 'places/:id', title: 'Edit place', component: UpdatePlaceComponent},
  {path: 'events', title: 'Events', component: MyEventsComponent},
  {path: 'events/:id', title: 'Edit event', component: UpdateEventComponent}
];
