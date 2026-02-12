import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatMenuModule } from '@angular/material/menu';
import { PlaceResponse } from '../../../place/data-access/place-response';
import { PlaceService } from '../../../place/data-access/place.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { SelectionPlaceService } from '../../../place/data-access/selection-place.service';
import { CreationCardComponent, CreationCardData } from '../../ui/creation-card/creation-card.component';
import { TranslateService, TranslateModule } from "@ngx-translate/core";

@Component({
  selector: 'my-place',
  imports: [
    CommonModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatMenuModule,
    TranslateModule,
    CreationCardComponent
  ],
  templateUrl: './my-places.component.html',
  styleUrl: './my-places.component.css'
})
export class MyPlacesComponent implements OnInit {
  public places: PlaceResponse[] = [];
  public cards: CreationCardData[] = [];
  public isLoading = true;
  public sortBy: 'name' | 'recent' | 'status' = 'name';
  public filterStatus: 'all' | 'open' | 'closed' = 'all';

  private navigationService = inject(NavigationService);
  private selectionPlaceService = inject(SelectionPlaceService);
  private placeService = inject(PlaceService);
  private translate = inject(TranslateService);

  ngOnInit(): void {
    this.loadPlaces();
  }

  private loadPlaces(): void {
    this.placeService.getPlacesByPlaceOwner().subscribe({
      next: (places: PlaceResponse[]) => {
        this.places = places;
        this.updateCards();
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
      }
    });
  }

  private updateCards(): void {
    let filteredPlaces = [...this.places];

    // Apply filter
    if (this.filterStatus === 'open') {
      filteredPlaces = filteredPlaces.filter(p => p.isOpen);
    } else if (this.filterStatus === 'closed') {
      filteredPlaces = filteredPlaces.filter(p => !p.isOpen);
    }

    // Apply sort
    if (this.sortBy === 'name') {
      filteredPlaces.sort((a, b) => {
        const nameA = a.name || a.profile?.name || '';
        const nameB = b.name || b.profile?.name || '';
        return nameA.localeCompare(nameB);
      });
    } else if (this.sortBy === 'status') {
      filteredPlaces.sort((a, b) => (b.isOpen ? 1 : 0) - (a.isOpen ? 1 : 0));
    }

    this.cards = filteredPlaces.map(place => ({
      name: place.name || place.profile?.name || this.translate.instant('creation.myPlaces.noName'),
      aliasName: place.aliasName,
      photoUrl: place.photoUrl || place.profile?.photoUrl,
      description: place.description || place.profile?.description,
      subtitle: place.addressFormatted,
      status: place.isOpen ? 'active' as const : 'inactive' as const,
      badge: place.category
    }));
  }

  onCardClick(card: CreationCardData): void {
    this.navigationService.navigate(card.aliasName);
  }

  onEditClick(card: CreationCardData): void {
    const place = this.places.find(p => p.aliasName === card.aliasName);
    if (place) {
      this.selectionPlaceService.setItem(place);
    }
    this.navigationService.navigate('/my-creations/places', card.aliasName);
  }

  onSortChange(sort: 'name' | 'recent' | 'status'): void {
    this.sortBy = sort;
    this.updateCards();
  }

  onFilterChange(filter: 'all' | 'open' | 'closed'): void {
    this.filterStatus = filter;
    this.updateCards();
  }

  goBack(): void {
    this.navigationService.back();
  }

  getSortLabel(): string {
    switch (this.sortBy) {
      case 'name': return this.translate.instant('creation.myPlaces.name');
      case 'recent': return this.translate.instant('creation.myPlaces.recent');
      case 'status': return this.translate.instant('creation.myPlaces.status');
    }
  }

  getFilterLabel(): string {
    switch (this.filterStatus) {
      case 'all': return this.translate.instant('creation.myPlaces.all');
      case 'open': return this.translate.instant('creation.myPlaces.open');
      case 'closed': return this.translate.instant('creation.myPlaces.closed');
    }
  }
}
