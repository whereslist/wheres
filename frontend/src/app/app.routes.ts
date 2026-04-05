import { Routes } from '@angular/router';

import { authGuard } from './core/data-access/auth.guard';
import { HomeComponent } from './core/feature/home/home.component';
import { FeedComponent } from './core/feature/feed/feed.component';
import { LandingComponent } from './core/ui/landing/landing.component';
import { LoginComponent } from './authentication/feature/login/login.component';
import { CreateAccountComponent } from './account/feature/create-account/create-account.component';
import { CategoryComponent } from './category/feature/category/category.component';
import { SearchOverviewComponent } from "./search/feature/search-overview/search-overview.component";
import { ProfilePersonComponent } from './profile/feature/profile-person/profile-person.component';
import { ProfileOperatorComponent } from './profile/feature/profile-operator/profile-operator.component';
import { FindAccountComponent } from './core/feature/find-account/find-account.component';
import { QuestionsValidationComponent } from './core/feature/questions-validation/questions-validation.component';
import { ChangePasswordComponent } from './core/feature/change-password/change-password.component';
import { PageNotFoundComponent } from './core/ui/page-not-found/page-not-found.component';
import { profileRedirectGuard } from "./core/data-access/profile-redirect.guard";
import { aliasTypeResolver } from "./core/data-access/alias-type.resolver";
import { ProfileQrPageComponent } from "./profile/ui/profile-qr-page/profile-qr-page.component";
import { FollowingListComponent } from "./follow/feature/following-list/following-list.component";
import { FavoritesListComponent } from './favorite/feature/favorites-list/favorites-list.component';
import { locationRequiredGuard } from './core/data-access/location-required.guard';
import { adminGuard } from './core/data-access/admin.guard';
import { PlacesSearchComponent } from './search/feature/places-search/places-search.component';
import { EventsSearchComponent } from './search/feature/events-search/events-search.component';
import { ActivitiesSearchComponent } from './search/feature/activities-search/activities-search.component';
import { PersonsSearchComponent } from './search/feature/persons-search/persons-search.component';
import { PlaceReviewsPageComponent } from './place/feature/place-reviews-page/place-reviews-page.component';
import { PersonAgendaPageComponent } from './profile/feature/person-agenda-page/person-agenda-page.component';
import { ProductDetailComponent } from './product/feature/product-detail/product-detail.component';
import { ProductsSearchComponent } from './search/feature/products-search/products-search.component';
import { ServiceDetailComponent } from './service/feature/service-detail/service-detail.component';
import { ServicesSearchComponent } from './search/feature/services-search/services-search.component';
import { ServiceReviewsPageComponent } from './service/feature/service-reviews-page/service-reviews-page.component';
import { AnnouncementDetailComponent } from './announcement/feature/announcement-detail/announcement-detail.component';
import { AnnouncementsSearchComponent } from './search/feature/announcements-search/announcements-search.component';
import { PostDetailComponent } from './post/feature/post-detail/post-detail.component';
import { ProvidersSearchComponent } from './search/feature/providers-search/providers-search.component';
import { ProfileMePageComponent } from './profile/feature/profile-me-page/profile-me-page.component';

export const APP_ROUTES: Routes = [
  {
    path: 'search', title: 'Search', component: SearchOverviewComponent, canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'places', title: 'Places', component: PlacesSearchComponent, canActivate: [authGuard, locationRequiredGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'events', title: 'Events', component: EventsSearchComponent, canActivate: [authGuard, locationRequiredGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'activities', title: 'Activities', component: ActivitiesSearchComponent, canActivate: [authGuard, locationRequiredGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'persons', title: 'Persons', component: PersonsSearchComponent, canActivate: [authGuard, locationRequiredGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'market', title: 'Items', component: ProductsSearchComponent, canActivate: [authGuard, locationRequiredGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'services', title: 'Services', component: ServicesSearchComponent, canActivate: [authGuard, locationRequiredGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'announcements', title: 'Announcements', component: AnnouncementsSearchComponent, canActivate: [authGuard, locationRequiredGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'providers', title: 'Providers', component: ProvidersSearchComponent, canActivate: [authGuard, locationRequiredGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'alerts', title: 'Alerts',
    loadComponent: () => import('./neighborhood-alert/feature/alerts-page/alerts-page.component').then(m => m.AlertsPageComponent),
    canActivate: [authGuard, locationRequiredGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'map', title: 'Map',
    loadComponent: () => import('./map/feature/live-map/live-map.component').then(m => m.LiveMapComponent),
    canActivate: [authGuard, locationRequiredGuard],
    data: { isPublic: true }
  },
  {
    path: 'categories', title: 'Categories', component: CategoryComponent, canActivate: [authGuard],
    data: { isPublic: true, layout: 'public' }
  },
  {
    path: 'login', title: 'Login', component: LoginComponent, canActivate: [authGuard],
    data: { isGuestOnly: true, layout: 'public' }
  },
  {
    path: 'register', title: 'Register', component: CreateAccountComponent, canActivate: [authGuard],
    data: { isGuestOnly: true, layout: 'public' }
  },
  {
    path: 'find-account', title: 'Find account', component: FindAccountComponent, canActivate: [authGuard],
    data: { isGuestOnly: true, layout: 'public' }
  },
  {
    path: 'questions-validation',
    title: 'Questions validation',
    component: QuestionsValidationComponent,
    canActivate: [authGuard],
    data: { isGuestOnly: true, layout: 'public' }
  },
  {
    path: 'change-password', title: 'Change password', component: ChangePasswordComponent, canActivate: [authGuard],
    data: { isGuestOnly: true, layout: 'public' }
  },
  {
    path: 'page-not-found', title: 'Page not found', component: PageNotFoundComponent, canActivate: [authGuard],
    data: { isPublic: true, layout: 'public' }
  },
  {
    path: 'create',
    loadChildren: () => import('./creations/create.routes').then(r => r.CREATE_ROUTES),
    canActivateChild: [authGuard],
    data: { isPublic: false, layout: 'main' }
  },
  {
    path: 'my-creations',
    loadChildren: () => import('./creations/creations.routes').then(r => r.CREATION_ROUTES),
    canActivateChild: [authGuard],
    data: { isPublic: false, layout: 'main' }
  },
  {
    path: 'following', title: 'Following', component: FollowingListComponent, canActivate: [authGuard],
    data: { isPublic: false, layout: 'main' }
  },
  {
    path: 'favorites', title: 'Favorites', component: FavoritesListComponent, canActivate: [authGuard],
    data: { isPublic: false, layout: 'main' }
  },
  {
    path: 'settings',
    loadChildren: () => import('./setting/settings.routes').then(r => r.SETTINGS_ROUTES),
    canActivateChild: [authGuard],
    data: { isPublic: false, layout: 'settings' }
  },
  {
    path: 'admin',
    loadChildren: () => import('./admin/admin.routes').then(r => r.ADMIN_ROUTES),
    canActivate: [adminGuard],
    data: { isPublic: false, layout: 'main' }
  },
  {
    path: 'feed', title: 'Feed', component: FeedComponent, canActivate: [authGuard],
    data: { isPublic: false, layout: 'main' }
  },
  {
    path: 'profile', title: 'Profile', component: ProfilePersonComponent, canActivate: [profileRedirectGuard],
    data: { isPublic: false, layout: 'main' }
  },
  {
    path: 'about', title: 'Wheres', component: LandingComponent, canActivate: [authGuard],
    data: { isGuestOnly: true }
  },
  {
    path: 'home', title: 'Wheres', component: HomeComponent, canActivate: [authGuard],
    data: { isGuestOnly: true, layout: 'main' }
  },
  {
    path: 'items/:slug', title: 'Market', component: ProductDetailComponent, canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'services/:slug', title: 'Service', component: ServiceDetailComponent, canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'services/:slug/reviews', title: 'Service Reviews', component: ServiceReviewsPageComponent, canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'announcements/:slug', title: 'Announcement', component: AnnouncementDetailComponent, canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'post/:slug', title: 'Post', component: PostDetailComponent, canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'activities/:slug', title: 'Activity',
    loadComponent: () => import('./activity/feature/activity-detail/activity-detail.component').then(m => m.ActivityDetailComponent),
    canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: 'alert/:slug', title: 'Alert',
    loadComponent: () => import('./neighborhood-alert/feature/alert-detail/alert-detail.component').then(m => m.AlertDetailComponent),
    canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: ':aliasName/channels/:channelSlug/:topicSlug', title: 'Topic',
    loadComponent: () => import('./community/feature/community-channels/community-channels.component').then(m => m.CommunityChannelsComponent),
    canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: ':aliasName/channels/:channelSlug', title: 'Channel',
    loadComponent: () => import('./community/feature/community-channel-topics/community-channel-topics.component').then(m => m.CommunityChannelTopicsComponent),
    canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: ':aliasName/channels', title: 'Channels',
    loadComponent: () => import('./community/feature/community-channels-list/community-channels-list.component').then(m => m.CommunityChannelsListComponent),
    canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: ':aliasName/members', title: 'Members',
    loadComponent: () => import('./community/feature/community-members-page/community-members-page.component').then(m => m.CommunityMembersPageComponent),
    canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: ':aliasName/me', title: 'Profile Me', component: ProfileMePageComponent, canActivate: [authGuard],
    data: { isPublic: true }
  },
  {
    path: ':aliasName', title: 'Profile', component: ProfileOperatorComponent, canActivate: [authGuard],
    resolve: {
      aliasType: aliasTypeResolver
    },
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: ':aliasName/agenda', title: 'Agenda', component: PersonAgendaPageComponent, canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: ':aliasName/reviews', title: 'Reviews', component: PlaceReviewsPageComponent, canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: ':aliasName/events', title: 'Events', loadComponent: () => import('./profile/feature/profile-events-page/profile-events-page.component').then(m => m.ProfileEventsPageComponent), canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: ':aliasName/items', title: 'Items', loadComponent: () => import('./profile/feature/profile-items-page/profile-items-page.component').then(m => m.ProfileItemsPageComponent), canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: ':aliasName/services', title: 'Services', loadComponent: () => import('./profile/feature/profile-services-page/profile-services-page.component').then(m => m.ProfileServicesPageComponent), canActivate: [authGuard],
    data: { isPublic: true, layout: 'main' }
  },
  {
    path: ':aliasName/qr', title: 'Profile', component: ProfileQrPageComponent, canActivate: [authGuard],
    resolve: {
      aliasType: aliasTypeResolver
    },
    data: { isPublic: true }
  },
  {
    path: '', title: 'Wheres', component: LandingComponent, canActivate: [authGuard],
    data: { isGuestOnly: true }
  },
  {
    path: '**', component: PageNotFoundComponent, canActivate: [authGuard],
    data: { isPublic: true, layout: 'public' }
  }
];
