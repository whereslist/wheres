import { Component, inject, signal, effect } from '@angular/core';
import { Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { LocationService } from '../../../shared/data-access/location.service';
import { NeighborhoodAlertService } from '../../data-access/neighborhood-alert.service';
import { NeighborhoodAlertDto } from '../../data-access/model/neighborhood-alert.model';

const MAX_PILLS = 3;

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
  selector: 'app-alert-nearby-widget',
  standalone: true,
  imports: [MatIconModule, TranslateModule],
  templateUrl: './alert-nearby-widget.component.html',
  styleUrl: './alert-nearby-widget.component.css'
})
export class AlertNearbyWidgetComponent {

  private readonly alertService = inject(NeighborhoodAlertService);
  private readonly router = inject(Router);
  private readonly translate = inject(TranslateService);
  readonly locationService = inject(LocationService);

  readonly alerts = signal<NeighborhoodAlertDto[]>([]);

  constructor() {
    effect(() => {
      const lat = this.locationService.latitude();
      const lon = this.locationService.longitude();
      if (lat !== null && lon !== null) {
        this.alertService.getNearby(lat, lon, this.locationService.radiusKm()).subscribe({
          next: (list) => this.alerts.set(list.slice(0, MAX_PILLS)),
          error: () => { }
        });
      }
    });
  }

  alertColor(category: string): string {
    return CATEGORY_COLOR[category] ?? '#757575';
  }

  alertIcon(type: string): string {
    return TYPE_ICON[type] ?? 'warning';
  }

  alertDistanceKm(alert: NeighborhoodAlertDto): string {
    const lat = this.locationService.latitude();
    const lon = this.locationService.longitude();
    if (lat === null || lon === null) return '';
    const d = this.haversineKm(lat, lon, Number(alert.latitude), Number(alert.longitude));
    return d < 1 ? `${Math.round(d * 1000)}m` : `${d.toFixed(1)}km`;
  }

  alertTimeAgo(createdAt: string): string {
    const diff = Date.now() - new Date(createdAt).getTime();
    const mins = Math.floor(diff / 60_000);
    if (mins < 1) return this.translate.instant('feed.time.now');
    if (mins < 60) return this.translate.instant('feed.time.minutes', { count: mins });
    const hours = Math.floor(mins / 60);
    if (hours < 24) return this.translate.instant('feed.time.hours', { count: hours });
    return this.translate.instant('feed.time.days', { count: Math.floor(hours / 24) });
  }

  openAlert(slug: string): void {
    this.router.navigate(['/alert', slug]);
  }

  seeMore(): void {
    this.router.navigate(['/alerts']);
  }

  private haversineKm(lat1: number, lon1: number, lat2: number, lon2: number): number {
    const R = 6371;
    const dLat = (lat2 - lat1) * Math.PI / 180;
    const dLon = (lon2 - lon1) * Math.PI / 180;
    const a = Math.sin(dLat / 2) ** 2
      + Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) * Math.sin(dLon / 2) ** 2;
    return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  }
}
