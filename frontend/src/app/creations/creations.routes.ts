import { Routes } from "@angular/router";
import { MyPlacesComponent } from "./feature/my-places/my-places.component";
import { MyEventsComponent } from "./feature/my-events/my-events.component";
import { CreationDetailComponent } from "./ui/creation-detail/creation-detail.component";
import { UpdatePlaceComponent } from "./feature/update-place/update-place.component";
import { UpdateEventComponent } from "./feature/update-event/update-event.component";
import { MyProductsComponent } from "./feature/my-products/my-products.component";
import { MyServicesComponent } from "./feature/my-services/my-services.component";
import { ProductEditComponent } from "../product/feature/product-edit/product-edit.component";
import { ServiceEditComponent } from "../service/feature/service-edit/service-edit.component";
import { MyAnnouncementsComponent } from "./feature/my-announcements/my-announcements.component";
import { AnnouncementEditComponent } from "../announcement/feature/announcement-edit/announcement-edit.component";
import { EditServiceProviderComponent } from "../service-provider/feature/edit-service-provider/edit-service-provider.component";
import { MyAlertsComponent } from "./feature/my-alerts/my-alerts.component";
import { AlertEditComponent } from "../neighborhood-alert/feature/alert-edit/alert-edit.component";
import { MyPostsComponent } from "./feature/my-posts/my-posts.component";
import { EditCommunityComponent } from "../community/feature/edit-community/edit-community.component";

export const CREATION_ROUTES: Routes = [
  { path: '', title: 'My creations', component: CreationDetailComponent, data: { layout: 'main' } },
  { path: 'places', title: 'Places', component: MyPlacesComponent, data: { layout: 'main' } },
  { path: 'places/:aliasName', title: 'Edit place', component: UpdatePlaceComponent, data: { layout: 'main' } },
  { path: 'events', title: 'Events', component: MyEventsComponent, data: { layout: 'main' } },
  { path: 'events/:aliasName', title: 'Edit event', component: UpdateEventComponent, data: { layout: 'main' } },
  {
    path: 'service-providers/:aliasName', title: 'Edit service provider', component: EditServiceProviderComponent, data: { layout: 'main' }
  },
  {
    path: 'communities/:aliasName', title: 'Edit community', component: EditCommunityComponent, data: { layout: 'main' }
  },
  { path: 'items', title: 'Market', component: MyProductsComponent, data: { layout: 'main' } },
  { path: 'items/:slug', title: 'Edit item', component: ProductEditComponent, data: { layout: 'main' } },
  { path: 'services', title: 'My Services', component: MyServicesComponent, data: { layout: 'main' } },
  { path: 'services/:slug', title: 'Edit service', component: ServiceEditComponent, data: { layout: 'main' } },
  { path: 'announcements', title: 'Announcements', component: MyAnnouncementsComponent, data: { layout: 'main' } },
  { path: 'announcements/:slug', title: 'Edit announcement', component: AnnouncementEditComponent, data: { layout: 'main' } },
  { path: 'alerts', title: 'My alerts', component: MyAlertsComponent, data: { layout: 'main' } },
  { path: 'alerts/:slug', title: 'Edit alert', component: AlertEditComponent, data: { layout: 'main' } },
  { path: 'posts', title: 'My posts', component: MyPostsComponent, data: { layout: 'main' } },
  {
    path: 'activities', title: 'My activities',
    loadComponent: () => import('./feature/my-activities/my-activities.component').then(m => m.MyActivitiesComponent),
    data: { layout: 'main' }
  },
  {
    path: 'activities/:slug', title: 'Edit activity',
    loadComponent: () => import('../activity/feature/activity-edit/activity-edit.component').then(m => m.ActivityEditComponent),
    data: { layout: 'main' }
  },
];
