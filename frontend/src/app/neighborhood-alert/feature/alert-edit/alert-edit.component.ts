import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { NeighborhoodAlertService } from '../../data-access/neighborhood-alert.service';
import { NeighborhoodAlertDto } from '../../data-access/model/neighborhood-alert.model';
import { EditPhotoCardComponent } from '../../../shared/ui/edit-photo-card/edit-photo-card.component';
import { EditSectionComponent } from '../../../shared/ui/edit-section/edit-section.component';
import { EditAddressSectionComponent } from '../../../address/feature/edit-address-section/edit-address-section.component';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';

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
  selector: 'app-alert-edit',
  standalone: true,
  imports: [
    CommonModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    TranslateModule,
    EditPhotoCardComponent,
    EditSectionComponent,
    EditAddressSectionComponent,
  ],
  templateUrl: './alert-edit.component.html',
  styleUrl: './alert-edit.component.css'
})
export class AlertEditComponent implements OnInit {

  private readonly alertService = inject(NeighborhoodAlertService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly snackBar = inject(MatSnackBar);
  private readonly translate = inject(TranslateService);
  private readonly navigationService = inject(NavigationService);

  readonly loading = signal(true);
  readonly alert = signal<NeighborhoodAlertDto | null>(null);

  private slug = '';

  ngOnInit(): void {
    this.slug = this.route.snapshot.paramMap.get('slug') ?? '';
    this.alertService.getBySlug(this.slug).subscribe({
      next: (a) => { this.alert.set(a); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }

  get alertColor(): string {
    return CATEGORY_COLOR[this.alert()?.category ?? ''] ?? '#666';
  }

  get alertTypeIcon(): string {
    return TYPE_ICON[this.alert()?.type ?? ''] ?? 'warning';
  }

  get alertTitle(): string {
    const a = this.alert();
    if (!a) return '';
    return this.translate.instant('alert.type.' + a.type);
  }

  get alertSubtitle(): string {
    const a = this.alert();
    if (!a) return '';
    return this.translate.instant('alert.category.' + a.category);
  }

  get descriptionConfig(): FormConfigModel {
    return {
      fields: [{
        name: 'description',
        type: 'textarea',
        label: this.translate.instant('alert.edit.descriptionLabel'),
        appearance: 'outline',
        rows: 4,
        defaultValue: this.alert()?.description ?? ''
      }]
    };
  }

  get descriptionData(): any {
    return { description: this.alert()?.description ?? '' };
  }

  saveDescription = (data: any): Observable<any> => {
    return this.alertService.update(this.slug, {
      description: data.description || null,
      locationLabel: this.alert()?.locationLabel ?? null,
    });
  };

  saveLocation = (addressDto: any): Observable<any> => {
    const label = addressDto.formattedAddress
      || addressDto.displayAddress
      || addressDto.fullAddress
      || null;
    return this.alertService.update(this.slug, {
      description: this.alert()?.description ?? null,
      locationLabel: label,
      latitude: addressDto.latitude ?? null,
      longitude: addressDto.longitude ?? null,
    });
  };

  uploadPhoto(file: File): void {
    this.alertService.uploadPhoto(this.slug, file).subscribe({
      next: ({ photoUrl }) => {
        const a = this.alert();
        if (a) this.alert.set({ ...a, photoUrl });
        this.snackBar.open(this.translate.instant('alert.edit.photoSuccess'), 'Ok', { duration: 2500 });
      },
      error: () => {
        this.snackBar.open(this.translate.instant('alert.edit.photoError'), '', { duration: 3000 });
      }
    });
  }

  goBack(): void {
    this.navigationService.back();
  }
}
