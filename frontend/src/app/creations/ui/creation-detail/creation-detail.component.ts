import { CommonModule } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { TranslateModule, TranslateService } from '@ngx-translate/core';

import { NavigationService } from '../../../shared/data-access/navigation.service';
import { NeighborhoodAlertService } from '../../../neighborhood-alert/data-access/neighborhood-alert.service';
import { NeighborhoodAlertDto } from '../../../neighborhood-alert/data-access/model/neighborhood-alert.model';
import { ServiceProviderApiService } from '../../../service-provider/data-access/service-provider-api.service';
import { ServiceProviderProfileResponse } from '../../../service-provider/data-access/model/service-provider.model';
import { PlaceService } from '../../../place/data-access/place.service';
import { EventService } from '../../../event/data-access/event.service';
import { ProductService } from '../../../product/data-access/product.service';
import { ServiceApiService } from '../../../service/data-access/service-api.service';
import { AnnouncementService } from '../../../announcement/data-access/announcement.service';
import { PlaceResponse } from '../../../place/data-access/place-response';
import { EventProfileResponse } from '../../../event/data-access/model/event-profile-response';
import { ProductResponse } from '../../../product/data-access/model/product.model';
import { ServiceResponse } from '../../../service/data-access/model/service.model';
import { AnnouncementResponse } from '../../../announcement/data-access/model/announcement.model';
import { CreationCardComponent, CreationCardData } from '../creation-card/creation-card.component';
import { SelectionPlaceService } from '../../../place/data-access/selection-place.service';
import { ActivityService } from '../../../activity/data-access/activity.service';
import { ActivityResponse } from '../../../activity/data-access/model/activity.model';

interface CreationSection {
  title: string;
  icon: string;
  type: 'places' | 'events' | 'products' | 'services' | 'announcements' | 'serviceProvider' | 'alerts' | 'activities';
  items: CreationCardData[];
  originalItems: any[];
  routerLink: string[];
  maxVisible: number;
  hasMore: boolean;
  totalCount: number;
}

@Component({
  selector: 'app-creation-detail',
  imports: [
    CommonModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    RouterLink,
    CreationCardComponent,
    TranslateModule
  ],
  templateUrl: './creation-detail.component.html',
  styleUrl: './creation-detail.component.css'
})
export class CreationDetailComponent implements OnInit {
  private navigationService = inject(NavigationService);
  private translate = inject(TranslateService);
  private alertService = inject(NeighborhoodAlertService);
  private placeService = inject(PlaceService);
  private eventService = inject(EventService);
  private productService = inject(ProductService);
  private serviceApiService = inject(ServiceApiService);
  private announcementService = inject(AnnouncementService);
  private selectionPlaceService = inject(SelectionPlaceService);
  private serviceProviderApi = inject(ServiceProviderApiService);
  private activityService = inject(ActivityService);

  isLoading = true;
  myServiceProvider = signal<ServiceProviderProfileResponse | null>(null);

  sections: CreationSection[] = [];

  private readonly MAX_VISIBLE_ITEMS = 4;

  ngOnInit(): void {
    this.loadCreations();
  }

  private loadCreations(): void {
    this.serviceProviderApi.getMe().subscribe({
      next: (profile: ServiceProviderProfileResponse | null) => this.myServiceProvider.set(profile),
      error: () => { }
    });

    forkJoin({
      places: this.placeService.getPlacesByPlaceOwner().pipe(
        catchError(() => of([] as PlaceResponse[]))
      ),
      events: this.eventService.getEventsByOwner().pipe(
        catchError(() => of([] as EventProfileResponse[]))
      ),
      products: this.productService.getMyProducts(0, 100).pipe(
        catchError(() => of({ content: [] as ProductResponse[], totalElements: 0, totalPages: 0, number: 0, size: 100, first: true, last: true, empty: true }))
      ),
      services: this.serviceApiService.getMyServices(0, 100).pipe(
        catchError(() => of({ content: [] as ServiceResponse[], totalElements: 0, totalPages: 0, number: 0, size: 100, first: true, last: true, empty: true }))
      ),
      announcements: this.announcementService.getMyAnnouncements(0, 100).pipe(
        catchError(() => of({ content: [] as AnnouncementResponse[], totalElements: 0, totalPages: 0, number: 0, size: 100, first: true, last: true, empty: true }))
      ),
      serviceProviderProfile: this.serviceProviderApi.getMe().pipe(catchError(() => of(null as ServiceProviderProfileResponse | null))),
      alerts: this.alertService.getMine().pipe(catchError(() => of([] as NeighborhoodAlertDto[]))),
      activities: this.activityService.getMyActivities(0, 100).pipe(
        catchError(() => of({ content: [] as ActivityResponse[], totalElements: 0, totalPages: 0, number: 0, size: 100, first: true, last: true, empty: true }))
      )
    }).subscribe(({ places, events, products, services, announcements, serviceProviderProfile, alerts, activities }) => {
      this.sections = [];
      if (serviceProviderProfile) {
        // add service provider profile as its own small section so it renders with creation cards
        this.sections.push(this.createServiceProviderSection(serviceProviderProfile));
      }

      if (places.length > 0) {
        this.sections.push(this.createPlacesSection(places));
      }

      if (events.length > 0) {
        this.sections.push(this.createEventsSection(events));
      }

      if (products.content.length > 0) {
        this.sections.push(this.createProductsSection(products.content));
      }

      if (services.content.length > 0) {
        this.sections.push(this.createServicesSection(services.content));
      }

      if (announcements.content.length > 0) {
        this.sections.push(this.createAnnouncementsSection(announcements.content));
      }

      if (alerts.length > 0) {
        this.sections.push(this.createAlertsSection(alerts));
      }

      if (activities.content.length > 0) {
        this.sections.push(this.createActivitiesSection(activities.content));
      }

      this.isLoading = false;
    });
  }

  private createPlacesSection(places: PlaceResponse[]): CreationSection {
    const items: CreationCardData[] = places.map(place => ({
      name: place.name || place.profile?.name || 'Sem nome',
      aliasName: place.aliasName,
      photoUrl: place.photoUrl || place.profile?.photoUrl,
      description: place.description || place.profile?.description,
      subtitle: place.addressFormatted,
      status: place.isOpen ? 'active' : 'inactive',
      badge: place.category
    }));

    return {
      title: 'creation.detail.myPlaces',
      icon: 'place',
      type: 'places',
      items: items.slice(0, this.MAX_VISIBLE_ITEMS),
      originalItems: places,
      routerLink: ['/my-creations', 'places'],
      maxVisible: this.MAX_VISIBLE_ITEMS,
      hasMore: places.length > this.MAX_VISIBLE_ITEMS,
      totalCount: places.length
    };
  }

  private createEventsSection(events: EventProfileResponse[]): CreationSection {
    const items: CreationCardData[] = events.map(event => ({
      name: event.profile.name,
      aliasName: event.aliasName,
      photoUrl: event.profile.photoUrl,
      description: event.profile.description,
      subtitle: this.formatEventDate(event.startDate),
      status: this.getEventStatus(event),
      badge: event.placeName || undefined
    }));

    return {
      title: 'creation.detail.myEvents',
      icon: 'event',
      type: 'events',
      items: items.slice(0, this.MAX_VISIBLE_ITEMS),
      originalItems: events,
      routerLink: ['/my-creations', 'events'],
      maxVisible: this.MAX_VISIBLE_ITEMS,
      hasMore: events.length > this.MAX_VISIBLE_ITEMS,
      totalCount: events.length
    };
  }

  private createProductsSection(products: ProductResponse[]): CreationSection {
    const items: CreationCardData[] = products.map(p => ({
      name: p.title,
      aliasName: p.slug,
      showAlias: false,
      photoUrl: p.photoUrls?.[0] ?? undefined,
      description: p.description ?? undefined,
      subtitle: p.addressFormatted ?? undefined,
      status: p.status === 'ACTIVE' ? 'active' : p.status === 'SOLD' ? 'past' : 'inactive',
      badge: p.condition === 'NEW' ? 'Novo' : 'Usado'
    }));

    return {
      title: 'creation.detail.myProducts',
      icon: 'storefront',
      type: 'products',
      items: items.slice(0, this.MAX_VISIBLE_ITEMS),
      originalItems: products,
      routerLink: ['/my-creations', 'items'],
      maxVisible: this.MAX_VISIBLE_ITEMS,
      hasMore: products.length > this.MAX_VISIBLE_ITEMS,
      totalCount: products.length
    };
  }

  private createServicesSection(services: ServiceResponse[]): CreationSection {
    const items: CreationCardData[] = services.map(s => ({
      name: s.title,
      aliasName: s.slug,
      showAlias: false,
      photoUrl: s.photoUrls?.[0] ?? undefined,
      description: s.description ?? undefined,
      subtitle: s.addressFormatted ?? undefined,
      status: s.status === 'ACTIVE' ? 'active' : 'inactive',
      badge: s.mode === 'REMOTE' ? 'Remoto' : s.mode === 'BOTH' ? 'Remoto/Presencial' : 'Presencial'
    }));

    return {
      title: 'creation.detail.myServices',
      icon: 'star',
      type: 'services',
      items: items.slice(0, this.MAX_VISIBLE_ITEMS),
      originalItems: services,
      routerLink: ['/my-creations', 'services'],
      maxVisible: this.MAX_VISIBLE_ITEMS,
      hasMore: services.length > this.MAX_VISIBLE_ITEMS,
      totalCount: services.length
    };
  }

  private createAnnouncementsSection(announcements: AnnouncementResponse[]): CreationSection {
    const items: CreationCardData[] = announcements.map(a => ({
      name: a.title,
      aliasName: a.slug,
      showAlias: false,
      photoUrl: a.photoUrls?.[0] ?? undefined,
      description: a.description ?? undefined,
      subtitle: a.addressFormatted ?? undefined,
      status: a.status === 'ACTIVE' ? 'active' : a.status === 'RESOLVED' ? 'past' : 'inactive',
      badge: a.announcementType
    }));

    return {
      title: 'creation.detail.myAnnouncements',
      icon: 'campaign',
      type: 'announcements',
      items: items.slice(0, this.MAX_VISIBLE_ITEMS),
      originalItems: announcements,
      routerLink: ['/my-creations', 'announcements'],
      maxVisible: this.MAX_VISIBLE_ITEMS,
      hasMore: announcements.length > this.MAX_VISIBLE_ITEMS,
      totalCount: announcements.length
    };
  }

  private createAlertsSection(alerts: NeighborhoodAlertDto[]): CreationSection {
    const items: CreationCardData[] = alerts.map(a => ({
      name: this.translate.instant('alert.type.' + a.type),
      aliasName: a.slug,
      showAlias: false,
      photoUrl: a.photoUrl ?? undefined,
      description: a.description ?? undefined,
      subtitle: a.locationLabel ?? undefined,
      status: a.status === 'ACTIVE' ? 'active' : a.status === 'DISMISSED' ? 'inactive' : 'past',
      badge: this.translate.instant('alert.category.' + a.category)
    }));

    return {
      title: 'creation.detail.myAlerts',
      icon: 'add_alert',
      type: 'alerts',
      items: items.slice(0, this.MAX_VISIBLE_ITEMS),
      originalItems: alerts,
      routerLink: ['/my-creations', 'alerts'],
      maxVisible: this.MAX_VISIBLE_ITEMS,
      hasMore: alerts.length > this.MAX_VISIBLE_ITEMS,
      totalCount: alerts.length
    };
  }

  private createActivitiesSection(activities: ActivityResponse[]): CreationSection {
    const items: CreationCardData[] = activities.map(a => ({
      name: a.title,
      aliasName: a.slug,
      showAlias: false,
      photoUrl: a.photoUrls?.[0] ?? undefined,
      description: a.description ?? undefined,
      subtitle: a.placeName ?? undefined,
      status: a.status === 'ACTIVE' ? 'active' : 'inactive' as any,
      badge: a.free ? 'Free' : undefined
    }));

    return {
      title: 'creation.detail.myActivities',
      icon: 'event_repeat',
      type: 'activities',
      items: items.slice(0, this.MAX_VISIBLE_ITEMS),
      originalItems: activities,
      routerLink: ['/my-creations', 'activities'],
      maxVisible: this.MAX_VISIBLE_ITEMS,
      hasMore: activities.length > this.MAX_VISIBLE_ITEMS,
      totalCount: activities.length
    };
  }

  private createServiceProviderSection(profile: ServiceProviderProfileResponse): CreationSection {
    const items: CreationCardData[] = [{
      name: profile.name,
      aliasName: profile.aliasName,
      photoUrl: profile.photoUrl ?? undefined,
      description: profile.description ?? undefined,
      subtitle: undefined,
      status: undefined,
      badge: undefined
    }];

    return {
      title: 'creation.detail.myServiceProvider',
      icon: 'handshake',
      type: 'serviceProvider',
      items: items,
      originalItems: [profile],
      routerLink: ['/', profile.aliasName],
      maxVisible: 1,
      hasMore: false,
      totalCount: 1
    };
  }

  private getEventStatus(event: EventProfileResponse): 'active' | 'inactive' | 'upcoming' | 'past' {
    if (event.isPast) return 'past';
    if (event.isHappening) return 'active';
    return 'upcoming';
  }

  private formatEventDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleDateString('pt-BR', {
      day: 'numeric',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  onCardClick(item: CreationCardData, section: CreationSection): void {
    if (section.type === 'products') {
      this.navigationService.navigate('/items', item.aliasName);
    } else if (section.type === 'services') {
      this.navigationService.navigate('/services', item.aliasName);
    } else if (section.type === 'announcements') {
      this.navigationService.navigate('/announcements', item.aliasName);
    } else if (section.type === 'alerts') {
      this.navigationService.navigate('/alert', item.aliasName);
    } else if (section.type === 'activities') {
      this.navigationService.navigate('/activities', item.aliasName);
    } else {
      this.navigationService.navigate(item.aliasName);
    }
  }

  onEditClick(item: CreationCardData, section: CreationSection): void {
    if (section.type === 'products') {
      this.navigationService.navigate('/my-creations/items', item.aliasName);
    } else if (section.type === 'services') {
      this.navigationService.navigate('/my-creations/services', item.aliasName);
    } else if (section.type === 'announcements') {
      this.navigationService.navigate('/my-creations', 'announcements', item.aliasName);
    } else if (section.type === 'alerts') {
      this.navigationService.navigate('/my-creations', 'alerts', item.aliasName);
    } else if (section.type === 'activities') {
      this.navigationService.navigate('/my-creations', 'activities', item.aliasName);
    } else if (section.type === 'places') {
      const originalPlace = section.originalItems.find(
        (p: PlaceResponse) => p.aliasName === item.aliasName
      );
      if (originalPlace) {
        this.selectionPlaceService.setItem(originalPlace);
      }
      this.navigationService.navigate('/my-creations/places', item.aliasName);
    } else if (section.type === 'serviceProvider') {
      this.navigationService.navigate('/my-creations', 'service-providers', item.aliasName);
    } else {
      this.navigationService.navigate('/my-creations/events', item.aliasName);
    }
  }

  navigateToCreate(): void {
    this.navigationService.navigate('/create');
  }

  onServiceProviderCardClick(item: CreationCardData): void {
    this.navigationService.navigate(item.aliasName);
  }

  onServiceProviderEditClick(item: CreationCardData): void {
    this.navigationService.navigate('/my-creations', 'service-providers', item.aliasName);
  }

  get hasNoCreations(): boolean {
    return !this.isLoading && this.sections.length === 0;
  }

  get totalCreations(): number {
    return this.sections.reduce((acc, section) => acc + section.originalItems.length, 0);
  }

  getSectionItemLabel(section: CreationSection): string {
    if (section.type === 'places') return 'creation.myPlaces.places';
    if (section.type === 'products') return 'creation.myProducts.products';
    if (section.type === 'services') return 'creation.myServices.services';
    if (section.type === 'announcements') return 'creation.myAnnouncements.announcements';
    return 'creation.myEvents.events';
  }
}
