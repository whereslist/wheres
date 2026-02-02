import {Component, ElementRef, inject, OnInit, ViewChild} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatIconModule} from '@angular/material/icon';
import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatCheckboxModule} from '@angular/material/checkbox';
import {MatSnackBar} from '@angular/material/snack-bar';
import {MatDialog} from '@angular/material/dialog';
import {PlaceService, UpdatePlaceDetailsDto} from '../../../place/data-access/place.service';
import {PlaceResponse} from '../../../place/data-access/place-response';
import {SelectionPlaceService} from '../../../place/data-access/selection-place.service';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {ActivatedRoute} from '@angular/router';
import {OpeningHoursModalComponent} from '../../../opening-hour/ui/opening-hours-modal/opening-hours-modal.component';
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
    this.editForm = this.fb.group({
      name: [this.place?.name || '', Validators.required],
      description: [this.place?.description || ''],
      isCommercial: [this.place?.isCommercial || false],
      isMobile: [this.place?.isMobile || false],
      isNature: [this.place?.isNature || false],
      isResidence: [this.place?.isResidence || false],
      isPublicSpace: [this.place?.isPublicSpace || false]
    });
  }

  private updateHasOpeningHours(): void {
    this.hasOpeningHours = !!(this.place?.openingHoursByDay && 
      Object.keys(this.place.openingHoursByDay).length > 0);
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
        if (this.place && response?.photoUrl) {
          this.place.photoUrl = response.photoUrl;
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
    this.dialog.open(OpeningHoursModalComponent, {
      data: {openingHoursByDay: this.place.openingHoursByDay},
      width: '500px'
    });
  }

  saveChanges(): void {
    if (!this.place || this.editForm.invalid) return;

    this.isSaving = true;
    const formValue = this.editForm.value;

    const updateDto: UpdatePlaceDetailsDto = {
      name: formValue.name,
      description: formValue.description,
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
          this.place.name = formValue.name;
          this.place.description = formValue.description;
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
