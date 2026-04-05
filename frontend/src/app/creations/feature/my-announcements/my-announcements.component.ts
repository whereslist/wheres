import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatMenuModule } from '@angular/material/menu';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { AnnouncementService } from '../../../announcement/data-access/announcement.service';
import { AnnouncementResponse } from '../../../announcement/data-access/model/announcement.model';

@Component({
  selector: 'app-my-announcements',
  imports: [
    CommonModule,
    RouterLink,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatMenuModule,
    TranslateModule
  ],
  templateUrl: './my-announcements.component.html',
  styleUrl: './my-announcements.component.css'
})
export class MyAnnouncementsComponent implements OnInit {

  announcements: AnnouncementResponse[] = [];
  filtered: AnnouncementResponse[] = [];
  isLoading = true;
  sortBy: 'recent' | 'name' = 'recent';
  filterStatus: 'all' | 'active' | 'resolved' | 'expired' = 'all';

  private navigationService = inject(NavigationService);
  private announcementService = inject(AnnouncementService);
  private translate = inject(TranslateService);

  ngOnInit(): void {
    this.announcementService.getMyAnnouncements(0, 100).subscribe({
      next: page => {
        this.announcements = page.content;
        this.updateFiltered();
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  private updateFiltered(): void {
    let list = [...this.announcements];

    if (this.filterStatus !== 'all') {
      list = list.filter(a => a.status === this.filterStatus.toUpperCase());
    }

    if (this.sortBy === 'name') {
      list.sort((a, b) => a.title.localeCompare(b.title));
    }

    this.filtered = list;
  }

  onSortChange(sort: 'recent' | 'name'): void {
    this.sortBy = sort;
    this.updateFiltered();
  }

  onFilterChange(filter: 'all' | 'active' | 'resolved' | 'expired'): void {
    this.filterStatus = filter;
    this.updateFiltered();
  }

  onCardClick(announcement: AnnouncementResponse): void {
    this.navigationService.navigate('/announcements', announcement.slug);
  }

  onEditClick(announcement: AnnouncementResponse): void {
    this.navigationService.navigate('/my-creations', 'announcements', announcement.slug);
  }

  goBack(): void {
    this.navigationService.back();
  }

  getSortLabel(): string {
    const map: Record<string, string> = {
      recent: this.translate.instant('creation.myAnnouncements.recent'),
      name: this.translate.instant('creation.myAnnouncements.name'),
    };
    return map[this.sortBy];
  }

  getFilterLabel(): string {
    const map: Record<string, string> = {
      all: this.translate.instant('creation.myAnnouncements.all'),
      active: this.translate.instant('announcement.status.active'),
      resolved: this.translate.instant('announcement.status.resolved'),
      expired: this.translate.instant('announcement.status.expired')
    };
    return map[this.filterStatus];
  }

  getTypeKey(type: string): string {
    return 'announcement.type.' + type.toLowerCase();
  }
}
