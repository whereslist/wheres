import {Component, ElementRef, inject, OnInit, ViewChild} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatIconModule} from '@angular/material/icon';
import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatCheckboxModule} from '@angular/material/checkbox';
import {MatSelectModule} from '@angular/material/select';
import {MatSnackBar} from '@angular/material/snack-bar';
import {MatDialog} from '@angular/material/dialog';
import {PlaceService, UpdatePlaceDetailsDto, OpeningHourDto} from '../../../place/data-access/place.service';
import {PlaceResponse} from '../../../place/data-access/place-response';
import {SelectionPlaceService} from '../../../place/data-access/selection-place.service';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {ActivatedRoute} from '@angular/router';
import {EditOpeningHoursModalComponent, OpeningHourEntry} from '../../../opening-hour/ui/edit-opening-hours-modal/edit-opening-hours-modal.component';
import {OpeningHourListComponent} from '../../../opening-hour/ui/opening-hour-list/opening-hour-list.component';

@Component({
  selector: 'app-update-place',
  imports: [
    ReactiveFormsModule,
    MatIconModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatCheckboxModule,
    MatSelectModule,
    OpeningHourListComponent
  ],
  templateUrl: './update-place.component.html',
  styleUrl: './update-place.component.css'
})
export class UpdatePlaceComponent implements OnInit {
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;

  private fb = inject(FormBuilder);
  private placeService = inject(PlaceService);
  private selectionPlaceService = inject(SelectionPlaceService);
  private navigationService = inject(NavigationService);
  private snackBar = inject(MatSnackBar);
  private dialog = inject(MatDialog);
  private route = inject(ActivatedRoute);

  place: PlaceResponse | null = null;
  editForm!: FormGroup;
  isLoading = true;
  isSaving = false;
  hasOpeningHours = false;

  // Helper getters for nested properties
  get placeName(): string {
    return this.place?.profile?.name || this.place?.name || '';
  }

  get placePhotoUrl(): string | undefined {
    return this.place?.profile?.photoUrl || this.place?.photoUrl;
  }

  get placeOpeningHours(): Record<number, unknown[]> | undefined {
    return this.place?.openingHours || this.place?.openingHoursByDay;
  }

  ngOnInit(): void {
    // Try to get the place from selection service first
    this.place = this.selectionPlaceService.getItem();

    if (this.place) {
      this.initializeForm();
      this.updateHasOpeningHours();
      this.isLoading = false;
    } else {
      // If not in selection service, try to load from route param
      const aliasName = this.route.snapshot.paramMap.get('id');
      if (aliasName) {
        this.loadPlaceByAlias(aliasName);
      } else {
        this.isLoading = false;
        this.navigationService.back();
      }
    }
  }

  private loadPlaceByAlias(aliasName: string): void {
    this.placeService.findByAliasName(aliasName).subscribe({
      next: (place: PlaceResponse) => {
        this.place = place;
        this.initializeForm();
        this.updateHasOpeningHours();
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
        this.snackBar.open('Erro ao carregar o lugar', 'Fechar', {duration: 3000});
      }
    });
  }

  private initializeForm(): void {
    // Use the nested structure from the API response
    const name = this.place?.profile?.name || this.place?.name || '';
    const description = this.place?.profile?.description || this.place?.description || '';
    const aliasName = this.place?.aliasName || '';
    const category = this.place?.category || '';
    const addressFormatted = this.place?.addressFormatted || '';
    const isCommercial = this.place?.filter?.isCommercial ?? this.place?.isCommercial ?? false;
    const isMobile = this.place?.filter?.isMobile ?? this.place?.isMobile ?? false;
    const isNature = this.place?.filter?.isNature ?? this.place?.isNature ?? false;
    const isResidence = this.place?.filter?.isResidence ?? this.place?.isResidence ?? false;
    const isPublicSpace = this.place?.filter?.isPublicSpace ?? this.place?.isPublicSpace ?? false;

    this.editForm = this.fb.group({
      name: [name, Validators.required],
      description: [description],
      aliasName: [aliasName, Validators.required],
      category: [category],
      addressFormatted: [addressFormatted],
      isCommercial: [isCommercial],
      isMobile: [isMobile],
      isNature: [isNature],
      isResidence: [isResidence],
      isPublicSpace: [isPublicSpace]
    });
  }

  private updateHasOpeningHours(): void {
    const openingHours = this.place?.openingHours || this.place?.openingHoursByDay;
    this.hasOpeningHours = !!(openingHours && Object.keys(openingHours).length > 0);
  }

  goBack(): void {
    this.navigationService.back();
  }

  openPhotoUpload(): void {
    this.fileInput.nativeElement.click();
  }

  onPhotoSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files[0]) {
      const file = input.files[0];
      this.uploadPhoto(file);
    }
  }

  private uploadPhoto(file: File): void {
    if (!this.place) return;

    this.isSaving = true;
    this.placeService.uploadPhotoMultipart(this.place.aliasName, file).subscribe({
      next: (response: PlaceResponse) => {
        this.isSaving = false;
        if (this.place) {
          // Update photo URL from nested response structure
          const newPhotoUrl = response?.profile?.photoUrl || response?.photoUrl;
          if (newPhotoUrl) {
            if (this.place.profile) {
              this.place.profile.photoUrl = newPhotoUrl;
            }
            this.place.photoUrl = newPhotoUrl;
          }
        }
        this.snackBar.open('Foto atualizada com sucesso!', 'Ok', {duration: 3000});
      },
      error: () => {
        this.isSaving = false;
        this.snackBar.open('Erro ao atualizar a foto', 'Fechar', {duration: 3000});
      }
    });
  }

  openOpeningHoursModal(): void {
    if (!this.place) return;
    const openingHours = this.place.openingHours || this.place.openingHoursByDay;
    const dialogRef = this.dialog.open(EditOpeningHoursModalComponent, {
      data: {openingHoursByDay: openingHours},
      width: '500px'
    });

    dialogRef.afterClosed().subscribe((result: OpeningHourEntry[] | null) => {
      if (result && this.place) {
        // Convert OpeningHourEntry[] to OpeningHourDto[]
        const openingHourDtos: OpeningHourDto[] = result.map(entry => ({
          dayOfWeek: entry.dayOfWeek,
          openingTime: entry.openingTime,
          closingTime: entry.closingTime
        }));
        
        // Save the opening hours to the backend
        this.isSaving = true;
        this.placeService.updateOpeningHours(this.place.aliasName, openingHourDtos).subscribe({
          next: () => {
            this.isSaving = false;
            // Reload place data to get updated hours
            this.loadPlaceByAlias(this.place!.aliasName);
            this.snackBar.open('Horários atualizados com sucesso!', 'Ok', {duration: 3000});
          },
          error: () => {
            this.isSaving = false;
            this.snackBar.open('Erro ao atualizar horários', 'Fechar', {duration: 3000});
          }
        });
      }
    });
  }

  saveChanges(): void {
    if (!this.place || this.editForm.invalid) return;

    this.isSaving = true;
    const formValue = this.editForm.value;

    const updateDto: UpdatePlaceDetailsDto = {
      name: formValue.name,
      description: formValue.description,
      aliasName: formValue.aliasName,
      category: formValue.category,
      addressFormatted: formValue.addressFormatted,
      isCommercial: formValue.isCommercial,
      isMobile: formValue.isMobile,
      isNature: formValue.isNature,
      isResidence: formValue.isResidence,
      isPublicSpace: formValue.isPublicSpace
    };

    this.placeService.updateDetails(this.place.aliasName, updateDto).subscribe({
      next: () => {
        this.isSaving = false;
        this.editForm.markAsPristine();
        // Update local place object
        if (this.place) {
          if (this.place.profile) {
            this.place.profile.name = formValue.name;
            this.place.profile.description = formValue.description;
          }
          this.place.name = formValue.name;
          this.place.description = formValue.description;
          this.place.aliasName = formValue.aliasName;
          this.place.category = formValue.category;
          this.place.addressFormatted = formValue.addressFormatted;
          this.place.isCommercial = formValue.isCommercial;
          this.place.isMobile = formValue.isMobile;
          this.place.isNature = formValue.isNature;
          this.place.isResidence = formValue.isResidence;
          this.place.isPublicSpace = formValue.isPublicSpace;
        }
        this.snackBar.open('Alterações salvas com sucesso!', 'Ok', {duration: 3000});
      },
      error: () => {
        this.isSaving = false;
        this.snackBar.open('Erro ao salvar alterações', 'Fechar', {duration: 3000});
      }
    });
  }
}
