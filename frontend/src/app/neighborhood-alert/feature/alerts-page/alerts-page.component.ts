import { Component, inject, signal, effect } from '@angular/core';
import { Location } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { TranslateModule } from '@ngx-translate/core';
import { LocationService } from '../../../shared/data-access/location.service';
import { NeighborhoodAlertService } from '../../data-access/neighborhood-alert.service';
import { NeighborhoodAlertDto } from '../../data-access/model/neighborhood-alert.model';
import { AlertCardComponent } from '../../ui/alert-card/alert-card.component';

@Component({
  selector: 'app-alerts-page',
  standalone: true,
  imports: [MatIconModule, MatButtonModule, MatProgressSpinnerModule, TranslateModule, AlertCardComponent],
  templateUrl: './alerts-page.component.html',
  styleUrl: './alerts-page.component.css'
})
export class AlertsPageComponent {

  private readonly alertService = inject(NeighborhoodAlertService);
  private readonly locationService = inject(LocationService);
  private readonly location = inject(Location);

  readonly alerts = signal<NeighborhoodAlertDto[]>([]);
  readonly loading = signal(true);

  constructor() {
    effect(() => {
      const lat = this.locationService.latitude();
      const lon = this.locationService.longitude();
      if (lat !== null && lon !== null) {
        this.loading.set(true);
        this.alertService.getNearby(lat, lon, this.locationService.radiusKm()).subscribe({
          next: (list) => {
            this.alerts.set(list);
            this.loading.set(false);
          },
          error: () => this.loading.set(false)
        });
      }
    });
  }

  goBack(): void {
    this.location.back();
  }
}
