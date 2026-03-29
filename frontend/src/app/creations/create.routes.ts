import { Routes } from "@angular/router";
import { CreateComponent } from "./ui/create/create.component";
import { CreatePlaceComponent } from "../place/feature/create-place/create-place.component";
import { CreateEventComponent } from "../event/feature/create-event/create-event.component";
import { ProductCreateComponent } from "../product/feature/product-create/product-create.component";
import { ServiceCreateComponent } from "../service/feature/service-create/service-create.component";
import { AnnouncementCreateComponent } from "../announcement/feature/announcement-create/announcement-create.component";
import { CreateServiceProviderComponent } from "../service-provider/feature/create-service-provider/create-service-provider.component";
import { PostCreateComponent } from "../post/feature/post-create/post-create.component";
import { CreateCommunityComponent } from "../community/feature/create-community/create-community.component";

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
    path: 'item', title: 'New item', component: ProductCreateComponent,
    data: { layout: 'main' }
  },
  {
    path: 'service', title: 'New service', component: ServiceCreateComponent,
    data: { layout: 'main' }
  },
  {
    path: 'announcement', title: 'New announcement', component: AnnouncementCreateComponent,
    data: { layout: 'main' }
  },
  {
    path: 'service-provider', title: 'New service provider profile', component: CreateServiceProviderComponent,
    data: { layout: 'main' }
  },
  {
    path: 'community', title: 'New community', component: CreateCommunityComponent,
    data: { layout: 'main' }
  },
  {
    path: 'post', title: 'New post', component: PostCreateComponent,
    data: { layout: 'main' }
  },
  {
    path: 'activity', title: 'New activity',
    loadComponent: () => import('../activity/feature/activity-create/activity-create.component').then(m => m.ActivityCreateComponent),
    data: { layout: 'main' }
  }
]
