import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatMenuModule } from '@angular/material/menu';
import { EventProfileResponse } from '../../../event/data-access/model/event-profile-response';
import { EventService } from '../../../event/data-access/event.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { TranslateModule, TranslateService } from "@ngx-translate/core";
import { CreationCardComponent, CreationCardData } from '../../ui/creation-card/creation-card.component';

@Component({
  selector: 'app-my-events',
  imports: [
    CommonModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatMenuModule,
    TranslateModule,
    CreationCardComponent
  ],
  templateUrl: './my-events.component.html',
  styleUrl: './my-events.component.css'
})
export class MyEventsComponent implements OnInit {
  public events: EventProfileResponse[] = [];
  public cards: CreationCardData[] = [];
  public isLoading = true;
  public sortBy: 'name' | 'date' | 'status' = 'date';
  public filterStatus: 'all' | 'upcoming' | 'happening' | 'past' = 'all';

  private navigationService = inject(NavigationService);
  private eventService = inject(EventService);
  private translate = inject(TranslateService);

  ngOnInit(): void {
    this.loadEvents();
  }

  private loadEvents(): void {
    this.eventService.getEventsByOwner().subscribe({
      next: (events: EventProfileResponse[]) => {
        this.events = events;
        this.updateCards();
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
      }
    });
  }

  private updateCards(): void {
    let filteredEvents = [...this.events];

    // Apply filter
    if (this.filterStatus === 'upcoming') {
      filteredEvents = filteredEvents.filter(e => !e.isPast && !e.isHappening);
    } else if (this.filterStatus === 'happening') {
      filteredEvents = filteredEvents.filter(e => e.isHappening);
    } else if (this.filterStatus === 'past') {
      filteredEvents = filteredEvents.filter(e => e.isPast);
    }

    // Apply sort
    if (this.sortBy === 'name') {
      filteredEvents.sort((a, b) => a.profile.name.localeCompare(b.profile.name));
    } else if (this.sortBy === 'date') {
      filteredEvents.sort((a, b) => new Date(a.startDate).getTime() - new Date(b.startDate).getTime());
    } else if (this.sortBy === 'status') {
      filteredEvents.sort((a, b) => {
        const statusOrder = { happening: 0, upcoming: 1, past: 2 };
        const statusA = a.isHappening ? 'happening' : (a.isPast ? 'past' : 'upcoming');
        const statusB = b.isHappening ? 'happening' : (b.isPast ? 'past' : 'upcoming');
        return statusOrder[statusA] - statusOrder[statusB];
      });
    }

    this.cards = filteredEvents.map(event => ({
      name: event.profile.name,
      aliasName: event.aliasName,
      photoUrl: event.profile.photoUrl,
      description: event.profile.description,
      subtitle: this.formatEventDate(event.startDate),
      status: this.getEventStatus(event),
      badge: event.placeName || undefined
    }));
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

  onCardClick(card: CreationCardData): void {
    this.navigationService.navigate(card.aliasName);
  }

  onEditClick(card: CreationCardData): void {
    this.navigationService.navigate('/my-creations/events', card.aliasName);
  }

  onSortChange(sort: 'name' | 'date' | 'status'): void {
    this.sortBy = sort;
    this.updateCards();
  }

  onFilterChange(filter: 'all' | 'upcoming' | 'happening' | 'past'): void {
    this.filterStatus = filter;
    this.updateCards();
  }

  goBack(): void {
    this.navigationService.back();
  }

  getSortLabel(): string {
    switch (this.sortBy) {
      case 'name': return this.translate.instant('creation.myEvents.name');
      case 'date': return this.translate.instant('creation.myEvents.date');
      case 'status': return this.translate.instant('creation.myEvents.status');
    }
  }

  getFilterLabel(): string {
    switch (this.filterStatus) {
      case 'all': return this.translate.instant('creation.myEvents.all');
      case 'upcoming': return this.translate.instant('creation.myEvents.comingSoon');
      case 'happening': return this.translate.instant('creation.myEvents.happening');
      case 'past': return this.translate.instant('creation.myEvents.finished');
    }
  }
}
