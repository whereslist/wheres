import { Component, inject, OnInit } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { CategoryService } from '../../../category/data-access/category.service';
import { PlaceService, OpeningHourDto } from '../../../place/data-access/place.service';
import { PlaceResponse } from '../../../place/data-access/place-response';
import { SelectionPlaceService } from '../../../place/data-access/selection-place.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { EditSectionComponent } from '../../../shared/ui/edit-section/edit-section.component';
import { EditPhotoCardComponent } from '../../../shared/ui/edit-photo-card/edit-photo-card.component';
import { EditAddressSectionComponent } from '../../../address/feature/edit-address-section/edit-address-section.component';
import { OpeningHourListComponent } from '../../../opening-hour/ui/opening-hour-list/opening-hour-list.component';
import { EditOpeningHoursModalComponent, OpeningHourEntry } from '../../../opening-hour/ui/edit-opening-hours-modal/edit-opening-hours-modal.component';
import { TranslateModule, TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-update-place',
  imports: [
    MatIconModule,
    MatButtonModule,
    EditSectionComponent,
    EditPhotoCardComponent,
    EditAddressSectionComponent,
    OpeningHourListComponent,
    TranslateModule
  ],
  templateUrl: './update-place.component.html',
  styleUrl: './update-place.component.css'
})
export class UpdatePlaceComponent implements OnInit {
  private placeService = inject(PlaceService);
  private selectionPlaceService = inject(SelectionPlaceService);
  private navigationService = inject(NavigationService);
  private snackBar = inject(MatSnackBar);
  private dialog = inject(MatDialog);
  private route = inject(ActivatedRoute);
  private categoryService = inject(CategoryService);
  private translate = inject(TranslateService);

  place: PlaceResponse | null = null;
  isLoading = true;
  isSavingHours = false;

  // === Section configs (declarative) ===

  get basicInfoConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'name', type: 'text',
          label: this.translate.instant('editPlace.name'),
          appearance: 'outline',
          validators: [{ type: 'required' }]
        },
        {
          name: 'aliasName', type: 'text',
          label: this.translate.instant('editPlace.alias'),
          appearance: 'outline',
          textPrefix: '&',
          validators: [{ type: 'required' }],
          hintText: this.translate.instant('editPlace.aliasHint')
        },
        {
          name: 'description', type: 'textarea',
          label: this.translate.instant('editPlace.description'),
          appearance: 'outline', rows: 3
        },
        {
          name: 'category', type: 'autocomplete',
          label: this.translate.instant('editPlace.category'),
          appearance: 'outline',
          dataSource: {
            type: 'remote-search',
            search: (q: string) => this.categoryService.search(q)
          },
          trackBy: 'id',
          displayBy: 'name'
        }
      ]
    };
  }

  get basicInfoData(): any {
    return {
      name: this.place?.profile?.name || this.place?.name || '',
      aliasName: this.place?.aliasName || '',
      description: this.place?.profile?.description || this.place?.description || '',
      category: this.place?.category || ''
    };
  }

  get characteristicsConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'isCommercial', type: 'checkbox',
          label: this.translate.instant('editPlace.isCommercial'),
          iconPrefix: 'storefront'
        },
        {
          name: 'isMobile', type: 'checkbox',
          label: this.translate.instant('editPlace.isMobile'),
          iconPrefix: 'directions_bus'
        },
        {
          name: 'isNature', type: 'checkbox',
          label: this.translate.instant('editPlace.isNature'),
          iconPrefix: 'park'
        },
        {
          name: 'isResidence', type: 'checkbox',
          label: this.translate.instant('editPlace.isResidence'),
          iconPrefix: 'house'
        },
        {
          name: 'isPublicSpace', type: 'checkbox',
          label: this.translate.instant('editPlace.isPublicSpace'),
          iconPrefix: 'location_city'
        }
      ]
    };
  }

  get characteristicsData(): any {
    return {
      isCommercial: this.place?.filter?.isCommercial ?? this.place?.isCommercial ?? false,
      isMobile: this.place?.filter?.isMobile ?? this.place?.isMobile ?? false,
      isNature: this.place?.filter?.isNature ?? this.place?.isNature ?? false,
      isResidence: this.place?.filter?.isResidence ?? this.place?.isResidence ?? false,
      isPublicSpace: this.place?.filter?.isPublicSpace ?? this.place?.isPublicSpace ?? false
    };
  }

  get tagsConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'tags',
          type: 'chip-list',
          label: this.translate.instant('editPlace.tags'),
          appearance: 'outline',
          maxItems: 5,
          placeholder: this.translate.instant('form.chipPlaceholder'),
        },
      ]
    };
  }

  get tagsData(): any {
    return { tags: this.place?.tags ?? [] };
  }

  saveTags = (data: any): Observable<any> => {
    return this.placeService.updateDetails(this.place!.aliasName, { tags: data.tags ?? [] });
  };

  // === Helper getters ===

  get placeName(): string {
    return this.place?.profile?.name || this.place?.name || '';
  }

  get placePhotoUrl(): string | null {
    return this.place?.profile?.photoUrl || this.place?.photoUrl || null;
  }

  get placeOpeningHours(): Record<number, unknown[]> | undefined {
    return this.place?.openingHours || this.place?.openingHoursByDay;
  }

  get hasOpeningHours(): boolean {
    const hours = this.placeOpeningHours;
    return !!(hours && Object.keys(hours).length > 0);
  }

  get currentLocationLabel(): string | null {
    return this.place?.address?.displayAddress ?? this.place?.addressFormatted ?? null;
  }

  // === Save callbacks ===

  saveBasicInfo = (data: any): Observable<any> => {
    const category = data.category && typeof data.category === 'object'
      ? data.category.name
      : data.category;
    return this.placeService.updateDetails(this.place!.aliasName, {
      name: data.name,
      description: data.description,
      aliasName: data.aliasName,
      category
    });
  };

  saveCharacteristics = (data: any): Observable<any> => {
    return this.placeService.updateDetails(this.place!.aliasName, {
      isCommercial: data.isCommercial,
      isMobile: data.isMobile,
      isNature: data.isNature,
      isResidence: data.isResidence,
      isPublicSpace: data.isPublicSpace
    });
  };

  saveAddress = (dto: any): Observable<any> => {
    const address = dto.address || dto;
    return this.placeService.updateAddress(this.place!.aliasName, address);
  };

  // === Lifecycle ===

  ngOnInit(): void {
    this.place = this.selectionPlaceService.getItem();

    if (this.place) {
      this.isLoading = false;
    } else {
      const aliasName = this.route.snapshot.paramMap.get('aliasName');
      if (aliasName) {
        this.loadPlace(aliasName);
      } else {
        this.isLoading = false;
        this.navigationService.back();
      }
    }
  }

  private loadPlace(aliasName: string): void {
    this.placeService.findByAliasName(aliasName).subscribe({
      next: (place) => {
        this.place = place;
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
        this.snackBar.open(
          this.translate.instant('editPlace.loadError'),
          this.translate.instant('form.close'),
          { duration: 3000 }
        );
      }
    });
  }

  uploadPhoto(file: File): void {
    this.placeService.uploadPhotoMultipart(this.place!.aliasName, file).subscribe({
      next: (response) => {
        const newPhotoUrl = response?.profile?.photoUrl || response?.photoUrl;
        if (this.place && newPhotoUrl) {
          if (this.place.profile) {
            this.place.profile.photoUrl = newPhotoUrl;
          }
          this.place.photoUrl = newPhotoUrl;
        }
        this.snackBar.open(this.translate.instant('editPlace.photoSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.snackBar.open(
          this.translate.instant('editPlace.photoError'),
          this.translate.instant('form.close'),
          { duration: 3000 }
        );
      }
    });
  }

  openOpeningHoursModal(): void {
    if (!this.place) return;
    const openingHours = this.place.openingHours || this.place.openingHoursByDay;
    const dialogRef = this.dialog.open(EditOpeningHoursModalComponent, {
      data: { openingHoursByDay: openingHours },
      width: '500px'
    });

    dialogRef.afterClosed().subscribe((result: OpeningHourEntry[] | null) => {
      if (result && this.place) {
        const openingHourDtos: OpeningHourDto[] = result.map(entry => ({
          dayOfWeek: entry.dayOfWeek,
          openingTime: entry.openingTime,
          closingTime: entry.closingTime
        }));

        this.isSavingHours = true;
        this.placeService.updateOpeningHours(this.place.aliasName, openingHourDtos).subscribe({
          next: () => {
            this.isSavingHours = false;
            this.loadPlace(this.place!.aliasName);
            this.snackBar.open(this.translate.instant('editPlace.hoursSuccess'), 'Ok', { duration: 3000 });
          },
          error: () => {
            this.isSavingHours = false;
            this.snackBar.open(
              this.translate.instant('editPlace.hoursError'),
              this.translate.instant('form.close'),
              { duration: 3000 }
            );
          }
        });
      }
    });
  }

  goBack(): void {
    this.navigationService.back();
  }
}
