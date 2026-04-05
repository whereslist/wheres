import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatMenuModule } from '@angular/material/menu';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { ActivityService } from '../../../activity/data-access/activity.service';
import { ActivityResponse, ActivityStatus } from '../../../activity/data-access/model/activity.model';

const STATUS_COLOR: Record<ActivityStatus, string> = {
  ACTIVE: '#00897b',
  PAUSED: '#ff9800',
  CANCELLED: '#f44336',
};

@Component({
  selector: 'app-my-activities',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, MatMenuModule, TranslateModule],
  templateUrl: './my-activities.component.html',
  styleUrl: './my-activities.component.css'
})
export class MyActivitiesComponent implements OnInit {

  private readonly activityService = inject(ActivityService);
  private readonly navigationService = inject(NavigationService);
  private readonly translate = inject(TranslateService);

  activities: ActivityResponse[] = [];
  filtered: ActivityResponse[] = [];
  isLoading = true;
  filterStatus: 'all' | 'active' | 'paused' | 'cancelled' = 'all';

  ngOnInit(): void {
    this.activityService.getMyActivities(0, 100).subscribe({
      next: (page) => {
        this.activities = page.content;
        this.updateFiltered();
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  private updateFiltered(): void {
    if (this.filterStatus === 'all') {
      this.filtered = [...this.activities];
    } else {
      this.filtered = this.activities.filter(a => a.status === this.filterStatus.toUpperCase());
    }
  }

  onFilterChange(filter: 'all' | 'active' | 'paused' | 'cancelled'): void {
    this.filterStatus = filter;
    this.updateFiltered();
  }

  onCardClick(activity: ActivityResponse): void {
    this.navigationService.navigate('/activities', activity.slug);
  }

  onEditClick(activity: ActivityResponse): void {
    this.navigationService.navigate('/my-creations', 'activities', activity.slug);
  }

  goBack(): void {
    this.navigationService.back();
  }

  statusColor(status: ActivityStatus): string {
    return STATUS_COLOR[status] ?? '#757575';
  }

  getFilterLabel(): string {
    const map: Record<string, string> = {
      all: this.translate.instant('creation.myActivities.all'),
      active: this.translate.instant('activity.status.ACTIVE'),
      paused: this.translate.instant('activity.status.PAUSED'),
      cancelled: this.translate.instant('activity.status.CANCELLED'),
    };
    return map[this.filterStatus];
  }
}
