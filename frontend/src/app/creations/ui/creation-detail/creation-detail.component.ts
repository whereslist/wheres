import { CommonModule } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { TranslateModule } from '@ngx-translate/core';

import { NavigationService } from '../../../shared/data-access/navigation.service';
import { PlaceService } from '../../../place/data-access/place.service';
import { EventService } from '../../../event/data-access/event.service';
import { PlaceResponse } from '../../../place/data-access/place-response';
import { EventProfileResponse } from '../../../event/data-access/model/event-profile-response';
import { CreationCardComponent, CreationCardData } from '../creation-card/creation-card.component';
import { SelectionPlaceService } from '../../../place/data-access/selection-place.service';

interface CreationSection {
  title: string;
  icon: string;
  type: 'places' | 'events';
  items: CreationCardData[];
  originalItems: any[];
  routerLink: string[];
  maxVisible: number;
  hasMore: boolean;
  totalCount: number;
}

@Component({
  selector: 'creation-detail',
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
  private placeService = inject(PlaceService);
  private eventService = inject(EventService);
  private selectionPlaceService = inject(SelectionPlaceService);

  isLoading = true;

  sections: CreationSection[] = [];

  private readonly MAX_VISIBLE_ITEMS = 4;

  ngOnInit(): void {
    this.loadCreations();
  }

  private loadCreations(): void {
    // Load both places and events - the backend will return empty if user doesn't have permission
    forkJoin({
      places: this.placeService.getPlacesByPlaceOwner().pipe(
        catchError(() => of([] as PlaceResponse[]))
      ),
      events: this.eventService.getEventsByOwner().pipe(
        catchError(() => of([] as EventProfileResponse[]))
      )
    }).subscribe(({ places, events }) => {
      this.sections = [];

      if (places.length > 0) {
        this.sections.push(this.createPlacesSection(places));
      }

      if (events.length > 0) {
        this.sections.push(this.createEventsSection(events));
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
    this.navigationService.navigate(item.aliasName);
  }

  onEditClick(item: CreationCardData, section: CreationSection): void {
    if (section.type === 'places') {
      const originalPlace = section.originalItems.find(
        (p: PlaceResponse) => p.aliasName === item.aliasName
      );
      if (originalPlace) {
        this.selectionPlaceService.setItem(originalPlace);
      }
      this.navigationService.navigate('/my-creations/places', item.aliasName);
    } else {
      this.navigationService.navigate('/my-creations/events', item.aliasName);
    }
  }

  navigateToCreate(): void {
    this.navigationService.navigate('/create');
  }

  get hasNoCreations(): boolean {
    return !this.isLoading && this.sections.length === 0;
  }

  get totalCreations(): number {
    return this.sections.reduce((acc, section) => acc + section.originalItems.length, 0);
  }

  getSectionRoute(section: CreationSection): string[] {
    return section.type === 'places' ? ['/my-creations', 'places'] : ['/my-creations', 'events'];
  }
}
