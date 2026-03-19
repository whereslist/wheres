import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatMenuModule } from '@angular/material/menu';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { NeighborhoodAlertService } from '../../../neighborhood-alert/data-access/neighborhood-alert.service';
import { NeighborhoodAlertDto } from '../../../neighborhood-alert/data-access/model/neighborhood-alert.model';

const CATEGORY_COLOR: Record<string, string> = {
  EMERGENCY: '#f44336',
  SECURITY: '#ff7043',
  URBAN: '#039be5',
  LOST_AND_FOUND: '#ab47bc',
};

const TYPE_ICON: Record<string, string> = {
  LOST_PET: 'pets', FOUND_PET: 'pets', STRAY_ANIMAL: 'catching_pokemon',
  LOST_ITEM: 'search', FOUND_ITEM: 'check_circle',
  SECURITY_ALERT: 'warning', SUSPICIOUS_ACTIVITY: 'visibility', THEFT_REPORT: 'policy',
  ROAD_BLOCKED: 'block', POWER_OUTAGE: 'bolt', WATER_OUTAGE: 'water_drop',
  HAZARD: 'report', NOISE_COMPLAINT: 'volume_up', POTHOLE: 'wrong_location',
  FIRE: 'local_fire_department', FLOOD: 'water', ACCIDENT: 'car_crash',
};

@Component({
  selector: 'app-my-alerts',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, MatMenuModule, TranslateModule],
  templateUrl: './my-alerts.component.html',
  styleUrl: './my-alerts.component.css'
})
export class MyAlertsComponent implements OnInit {

  private readonly alertService = inject(NeighborhoodAlertService);
  private readonly navigationService = inject(NavigationService);
  private readonly translate = inject(TranslateService);

  alerts: NeighborhoodAlertDto[] = [];
  filtered: NeighborhoodAlertDto[] = [];
  isLoading = true;
  filterStatus: 'all' | 'active' | 'expired' | 'dismissed' = 'all';

  ngOnInit(): void {
    this.alertService.getMine().subscribe({
      next: (alerts) => {
        this.alerts = alerts;
        this.updateFiltered();
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  private updateFiltered(): void {
    if (this.filterStatus === 'all') {
      this.filtered = [...this.alerts];
    } else {
      this.filtered = this.alerts.filter(a => a.status === this.filterStatus.toUpperCase());
    }
  }

  onFilterChange(filter: 'all' | 'active' | 'expired' | 'dismissed'): void {
    this.filterStatus = filter;
    this.updateFiltered();
  }

  onCardClick(alert: NeighborhoodAlertDto): void {
    this.navigationService.navigate('/alert', alert.slug);
  }

  onEditClick(alert: NeighborhoodAlertDto): void {
    this.navigationService.navigate('/my-creations', 'alerts', alert.slug);
  }

  goBack(): void {
    this.navigationService.back();
  }

  alertColor(category: string): string {
    return CATEGORY_COLOR[category] ?? '#757575';
  }

  alertIcon(type: string): string {
    return TYPE_ICON[type] ?? 'warning';
  }

  getFilterLabel(): string {
    const map: Record<string, string> = {
      all: this.translate.instant('creation.myAlerts.all'),
      active: this.translate.instant('alert.status.ACTIVE'),
      expired: this.translate.instant('alert.status.EXPIRED'),
      dismissed: this.translate.instant('alert.status.DISMISSED'),
    };
    return map[this.filterStatus];
  }
}
