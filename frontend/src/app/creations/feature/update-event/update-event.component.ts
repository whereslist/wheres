import {Component, ElementRef, inject, OnInit, ViewChild} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatIconModule} from '@angular/material/icon';
import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatSnackBar} from '@angular/material/snack-bar';
import {EventService, UpdateEventDetailsDto} from '../../../event/data-access/event.service';
import {EventProfileResponse} from '../../../event/data-access/model/event-profile-response';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {ActivatedRoute} from '@angular/router';

@Component({
  selector: 'app-update-event',
  imports: [
    ReactiveFormsModule,
    MatIconModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule
  ],
  templateUrl: './update-event.component.html',
  styleUrl: './update-event.component.css'
})
export class UpdateEventComponent implements OnInit {
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;

  private fb = inject(FormBuilder);
  private eventService = inject(EventService);
  private navigationService = inject(NavigationService);
  private snackBar = inject(MatSnackBar);
  private route = inject(ActivatedRoute);

  event: EventProfileResponse | null = null;
  editForm!: FormGroup;
  isLoading = true;
  isSaving = false;

  ngOnInit(): void {
    const aliasName = this.route.snapshot.paramMap.get('id');
    if (aliasName) {
      this.loadEventByAlias(aliasName);
    } else {
      this.isLoading = false;
      this.navigationService.back();
    }
  }

  private loadEventByAlias(aliasName: string): void {
    this.eventService.findByAliasName(aliasName).subscribe({
      next: (event: EventProfileResponse) => {
        this.event = event;
        this.initializeForm();
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
        this.snackBar.open('Erro ao carregar o evento', 'Fechar', {duration: 3000});
      }
    });
  }

  private initializeForm(): void {
    this.editForm = this.fb.group({
      name: [this.event?.profile?.name || '', Validators.required],
      description: [this.event?.profile?.description || ''],
      aliasName: [this.event?.aliasName || '', Validators.required],
      addressFormatted: [this.event?.addressFormatted || ''],
      startDate: [this.formatDateForInput(this.event?.startDate)],
      endDate: [this.formatDateForInput(this.event?.endDate)],
      capacity: [this.event?.capacity || null],
      externalUrl: [this.event?.externalUrl || '']
    });
  }

  private formatDateForInput(dateStr: string | null | undefined): string {
    if (!dateStr) return '';
    // Convert ISO string to datetime-local format (YYYY-MM-DDTHH:mm)
    const date = new Date(dateStr);
    return date.toISOString().slice(0, 16);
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
    if (!this.event) return;

    this.isSaving = true;
    this.eventService.uploadPhoto(this.event.aliasName, file).subscribe({
      next: (response: EventProfileResponse) => {
        this.isSaving = false;
        if (this.event && response?.profile?.photoUrl) {
          this.event.profile.photoUrl = response.profile.photoUrl;
        }
        this.snackBar.open('Foto atualizada com sucesso!', 'Ok', {duration: 3000});
      },
      error: () => {
        this.isSaving = false;
        this.snackBar.open('Erro ao atualizar a foto', 'Fechar', {duration: 3000});
      }
    });
  }

  saveChanges(): void {
    if (!this.event || this.editForm.invalid) return;

    this.isSaving = true;
    const formValue = this.editForm.value;

    const updateDto: UpdateEventDetailsDto = {
      name: formValue.name,
      description: formValue.description,
      aliasName: formValue.aliasName,
      addressFormatted: formValue.addressFormatted,
      startDate: formValue.startDate ? new Date(formValue.startDate).toISOString() : undefined,
      endDate: formValue.endDate ? new Date(formValue.endDate).toISOString() : undefined,
      capacity: formValue.capacity,
      externalUrl: formValue.externalUrl
    };

    this.eventService.updateDetails(this.event.aliasName, updateDto).subscribe({
      next: () => {
        this.isSaving = false;
        this.editForm.markAsPristine();
        // Update local event object
        if (this.event) {
          this.event.profile.name = formValue.name;
          this.event.profile.description = formValue.description;
          this.event.aliasName = formValue.aliasName;
          this.event.addressFormatted = formValue.addressFormatted;
          this.event.capacity = formValue.capacity;
          this.event.externalUrl = formValue.externalUrl;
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
