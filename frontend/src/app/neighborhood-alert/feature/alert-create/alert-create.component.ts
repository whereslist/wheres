import { Component, inject, signal, computed, ElementRef, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatBottomSheetRef } from '@angular/material/bottom-sheet';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { TranslateModule } from '@ngx-translate/core';
import { NeighborhoodAlertService } from '../../data-access/neighborhood-alert.service';
import { AlertCategory, NeighborhoodAlertDto, NeighborhoodAlertType } from '../../data-access/model/neighborhood-alert.model';
import { LocationService } from '../../../shared/data-access/location.service';
import { switchMap, of } from 'rxjs';

interface AlertTypeOption {
  type: NeighborhoodAlertType;
  icon: string;
}

const TYPE_OPTIONS: Record<AlertCategory, AlertTypeOption[]> = {
  LOST_AND_FOUND: [
    { type: 'LOST_PET', icon: 'pets' },
    { type: 'FOUND_PET', icon: 'pets' },
    { type: 'STRAY_ANIMAL', icon: 'pets' },
    { type: 'LOST_ITEM', icon: 'search' },
    { type: 'FOUND_ITEM', icon: 'check_circle' },
  ],
  SECURITY: [
    { type: 'SECURITY_ALERT', icon: 'warning' },
    { type: 'SUSPICIOUS_ACTIVITY', icon: 'visibility' },
    { type: 'THEFT_REPORT', icon: 'policy' },
  ],
  URBAN: [
    { type: 'ROAD_BLOCKED', icon: 'block' },
    { type: 'POWER_OUTAGE', icon: 'bolt' },
    { type: 'WATER_OUTAGE', icon: 'water_drop' },
    { type: 'HAZARD', icon: 'report' },
    { type: 'NOISE_COMPLAINT', icon: 'volume_up' },
    { type: 'POTHOLE', icon: 'wrong_location' },
  ],
  EMERGENCY: [
    { type: 'FIRE', icon: 'local_fire_department' },
    { type: 'FLOOD', icon: 'water' },
    { type: 'ACCIDENT', icon: 'car_crash' },
  ],
};

const CATEGORY_CONFIG: Record<AlertCategory, { icon: string; color: string }> = {
  LOST_AND_FOUND: { icon: 'pets', color: '#ab47bc' },
  SECURITY: { icon: 'security', color: '#ff7043' },
  URBAN: { icon: 'construction', color: '#039be5' },
  EMERGENCY: { icon: 'emergency', color: '#f44336' },
};

@Component({
  selector: 'app-alert-create',
  standalone: true,
  imports: [CommonModule, FormsModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, TranslateModule],
  templateUrl: './alert-create.component.html',
  styleUrl: './alert-create.component.css'
})
export class AlertCreateComponent {

  @ViewChild('fileInput') fileInputRef!: ElementRef<HTMLInputElement>;

  private readonly bottomSheetRef = inject(MatBottomSheetRef<AlertCreateComponent>);
  private readonly alertService = inject(NeighborhoodAlertService);
  readonly locationService = inject(LocationService);

  readonly step = signal<'category' | 'type' | 'details'>('category');
  readonly selectedCategory = signal<AlertCategory | null>(null);
  readonly selectedType = signal<NeighborhoodAlertType | null>(null);
  readonly description = signal('');
  readonly photoFile = signal<File | null>(null);
  readonly photoPreview = signal<string | null>(null);
  readonly submitting = signal(false);
  readonly error = signal<string | null>(null);

  readonly categories = Object.entries(CATEGORY_CONFIG) as [AlertCategory, { icon: string; color: string }][];
  readonly typeOptions = computed(() => {
    const cat = this.selectedCategory();
    return cat ? TYPE_OPTIONS[cat] : [];
  });

  selectCategory(cat: AlertCategory): void {
    this.selectedCategory.set(cat);
    this.step.set('type');
  }

  selectType(type: NeighborhoodAlertType): void {
    this.selectedType.set(type);
    this.step.set('details');
  }

  back(): void {
    if (this.step() === 'type') this.step.set('category');
    else if (this.step() === 'details') this.step.set('type');
    else this.bottomSheetRef.dismiss();
  }

  pickPhoto(): void {
    this.fileInputRef.nativeElement.click();
  }

  onFileChange(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0] ?? null;
    this.photoFile.set(file);
    if (file) {
      const reader = new FileReader();
      reader.onload = (e) => this.photoPreview.set(e.target?.result as string);
      reader.readAsDataURL(file);
    } else {
      this.photoPreview.set(null);
    }
  }

  removePhoto(): void {
    this.photoFile.set(null);
    this.photoPreview.set(null);
    if (this.fileInputRef) this.fileInputRef.nativeElement.value = '';
  }

  submit(): void {
    const type = this.selectedType();
    const lat = this.locationService.latitude();
    const lon = this.locationService.longitude();
    if (!type || lat === null || lon === null) return;

    this.submitting.set(true);
    this.error.set(null);

    this.alertService.create({
      type,
      description: this.description() || undefined,
      latitude: lat,
      longitude: lon,
    }).pipe(
      switchMap((alert: NeighborhoodAlertDto) => {
        const file = this.photoFile();
        if (file) {
          return this.alertService.uploadPhoto(alert.slug, file).pipe(
            switchMap(({ photoUrl }) => of({ ...alert, photoUrl }))
          );
        }
        return of(alert);
      })
    ).subscribe({
      next: (alert) => {
        this.submitting.set(false);
        this.bottomSheetRef.dismiss(alert);
      },
      error: () => {
        this.submitting.set(false);
        this.error.set('alert.create.error');
      }
    });
  }

  close(): void {
    this.bottomSheetRef.dismiss();
  }

  categoryConfig(cat: AlertCategory) {
    return CATEGORY_CONFIG[cat];
  }
}
