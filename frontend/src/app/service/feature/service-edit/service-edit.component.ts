import { Component, ElementRef, inject, OnInit, signal, ViewChild } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Observable, tap } from 'rxjs';
import { CdkDragDrop, DragDropModule, moveItemInArray } from '@angular/cdk/drag-drop';
import { EditSectionComponent } from '../../../shared/ui/edit-section/edit-section.component';
import { EditAddressSectionComponent } from '../../../address/feature/edit-address-section/edit-address-section.component';
import { ServiceApiService } from '../../data-access/service-api.service';
import { ServiceResponse, UpdateServiceDto } from '../../data-access/model/service.model';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { WeeklyAvailabilityPickerComponent, slotsToSlotsBitmask } from '../../../shared/ui/weekly-availability-picker/weekly-availability-picker.component';
import { CategoryService } from '../../../category/data-access/category.service';
import { PersonService } from '../../../person/data-access/person.service';
import { PlaceService } from '../../../place/data-access/place.service';
import { EventService } from '../../../event/data-access/event.service';
import { PlaceResponse } from '../../../place/data-access/place-response';
import { EventProfileResponse } from '../../../event/data-access/model/event-profile-response';

@Component({
  selector: 'app-service-edit',
  imports: [
    EditSectionComponent,
    EditAddressSectionComponent,
    WeeklyAvailabilityPickerComponent,
    MatProgressSpinnerModule,
    MatButtonModule,
    MatIconModule,
    TranslateModule,
    DragDropModule
  ],
  templateUrl: './service-edit.component.html',
  styleUrl: './service-edit.component.css'
})
export class ServiceEditComponent implements OnInit {
  @ViewChild('photoInput') photoInput!: ElementRef<HTMLInputElement>;

  private serviceApiService = inject(ServiceApiService);
  private categoryService = inject(CategoryService);
  private personService = inject(PersonService);
  private placeService = inject(PlaceService);
  private eventService = inject(EventService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);

  service = signal<ServiceResponse | null>(null);
  isLoading = signal(true);
  isUploadingPhoto = false;
  private slug!: string;

  // ── Section: Disponibilidade ──────────────────────────────────────────────
  availabilitySlots = signal<Record<string, string[]>>({});
  isSavingAvailability = signal(false);
  private _originalSlots: Record<string, string[]> = {};

  isAvailabilityDirty(): boolean {
    return JSON.stringify(this.availabilitySlots()) !== JSON.stringify(this._originalSlots);
  }

  saveAvailability(): void {
    const bitmask = slotsToSlotsBitmask(this.availabilitySlots());
    this.isSavingAvailability.set(true);
    this.serviceApiService.update(this.slug, { availabilitySlotsBitmask: bitmask }).subscribe({
      next: (updated) => {
        this.service.set(updated);
        this._originalSlots = { ...(updated.availableSlots ?? {}) };
        this.availabilitySlots.set(updated.availableSlots ?? {});
        this.isSavingAvailability.set(false);
        this.onSectionSuccess();
      },
      error: () => this.isSavingAvailability.set(false)
    });
  }

  // ── Section: Perfil público ───────────────────────────────────────────────
  personAliasName = signal<string | null>(null);
  availablePlaces = signal<PlaceResponse[]>([]);
  availableEvents = signal<EventProfileResponse[]>([]);
  selectedOwnerAlias = signal<string | null>(null);
  isSavingOwnerAlias = signal(false);

  ngOnInit(): void {
    this.slug = this.route.snapshot.paramMap.get('slug') ?? '';
    this.serviceApiService.getBySlug(this.slug).subscribe({
      next: (s) => {
        this.service.set(s);
        this.selectedOwnerAlias.set(s.ownerAliasName);
        this._originalSlots = { ...(s.availableSlots ?? {}) };
        this.availabilitySlots.set(s.availableSlots ?? {});
        this.isLoading.set(false);
        this.loadOwnerOptions();
      },
      error: () => {
        this.isLoading.set(false);
        this.snackBar.open('Serviço não encontrado.', 'Ok', { duration: 3000 });
        this.router.navigate(['/feed']);
      }
    });
  }

  private loadOwnerOptions(): void {
    this.personService.getCurrentPerson().subscribe({
      next: (person) => this.personAliasName.set(person.aliasName)
    });
    this.placeService.getPlacesByPlaceOwner().subscribe({
      next: (places) => this.availablePlaces.set(places)
    });
    this.eventService.getEventsByOwner().subscribe({
      next: (events) => this.availableEvents.set(events)
    });
  }

  selectOwnerAlias(aliasName: string): void {
    this.selectedOwnerAlias.set(aliasName);
  }

  saveOwnerAlias(): void {
    const selected = this.selectedOwnerAlias();
    const current = this.service()?.ownerAliasName;
    if (!selected || selected === current) return;
    const personAlias = this.personAliasName();
    const ownerAliasName = selected === personAlias ? '' : selected;
    this.isSavingOwnerAlias.set(true);
    this.serviceApiService.update(this.slug, { ownerAliasName }).subscribe({
      next: (updated) => {
        this.service.set(updated);
        this.selectedOwnerAlias.set(updated.ownerAliasName);
        this.isSavingOwnerAlias.set(false);
        this.snackBar.open(this.translate.instant('service.edit.profileSaveSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isSavingOwnerAlias.set(false);
        this.snackBar.open(this.translate.instant('service.form.saveEdit'), 'Ok', { duration: 3000 });
      }
    });
  }

  isOwnerAliasDirty(): boolean {
    return this.selectedOwnerAlias() !== this.service()?.ownerAliasName;
  }

  onBack(): void {
    this.router.navigate(['/s', this.slug]);
  }

  // ── Section: Categoria ────────────────────────────────────────────────────

  get categoryFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'category',
          type: 'autocomplete',
          label: this.translate.instant('service.form.category'),
          iconPrefix: 'category',
          appearance: 'fill',
          dataSource: {
            type: 'remote-search',
            search: (query: string) => this.categoryService.search(query),
          },
          trackBy: 'id',
          displayBy: 'name',
        },
      ]
    };
  }

  get categoryData() {
    const s = this.service();
    if (!s) return undefined;
    return {
      category: s.categoryId ? { id: s.categoryId, name: s.categoryName ?? '' } : null,
    };
  }

  saveCategory = (data: any): Observable<any> => {
    const dto: UpdateServiceDto = {
      categoryId: data.category?.id ?? undefined,
    };
    return this.serviceApiService.update(this.slug, dto).pipe(
      tap(updated => this.service.set(updated))
    );
  };

  // ── Section: Modalidade e preço unitário ──────────────────────────────────

  get listingFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'priceUnit',
          type: 'toggle-group',
          label: this.translate.instant('service.form.priceUnit'),
          options: [
            { value: 'TOTAL', label: this.translate.instant('service.priceUnit.total') },
            { value: 'HOURLY', label: this.translate.instant('service.priceUnit.hourly') },
            { value: 'DAILY', label: this.translate.instant('service.priceUnit.daily') },
            { value: 'MONTHLY', label: this.translate.instant('service.priceUnit.monthly') },
            { value: 'PER_SESSION', label: this.translate.instant('service.priceUnit.persession') },
          ],
          validators: [{ type: 'required' }],
        },
        {
          name: 'mode',
          type: 'toggle-group',
          label: this.translate.instant('service.form.modality'),
          options: [
            { value: 'ON_SITE', label: this.translate.instant('service.modality.inPerson') },
            { value: 'REMOTE', label: this.translate.instant('service.modality.remote') },
            { value: 'BOTH', label: this.translate.instant('service.modality.both') },
          ],
          validators: [{ type: 'required' }],
        },
        {
          name: 'experienceYears',
          type: 'number',
          label: this.translate.instant('service.form.experienceYears'),
          appearance: 'fill',
          iconPrefix: 'workspace_premium',
          validators: [{ type: 'min', value: 0 }, { type: 'max', value: 100 }],
        },
        {
          name: 'sessionDurationMinutes',
          type: 'number',
          label: this.translate.instant('service.form.sessionDurationMinutes'),
          appearance: 'fill',
          iconPrefix: 'schedule',
          validators: [{ type: 'min', value: 1 }],
        },
      ]
    };
  }

  get listingData() {
    const s = this.service();
    if (!s) return undefined;
    return {
      priceUnit: s.priceUnit ?? 'HOURLY',
      mode: s.mode ?? 'ON_SITE',
      experienceYears: s.experienceYears ?? null,
      sessionDurationMinutes: s.sessionDurationMinutes ?? null,
    };
  }

  saveListing = (data: any): Observable<any> => {
    const dto: UpdateServiceDto = {
      priceUnit: data.priceUnit,
      mode: data.mode || 'ON_SITE',
      experienceYears: data.experienceYears != null && data.experienceYears !== '' ? Number(data.experienceYears) : undefined,
      sessionDurationMinutes: data.sessionDurationMinutes != null && data.sessionDurationMinutes !== '' ? Number(data.sessionDurationMinutes) : undefined,
    };
    return this.serviceApiService.update(this.slug, dto).pipe(
      tap(updated => this.service.set(updated))
    );
  };

  // ── Section: Preço ────────────────────────────────────────────────────────

  get priceFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'price',
          type: 'money',
          label: this.translate.instant('service.form.price'),
          priceControlName: 'priceAmount',
          currencyControlName: 'priceCurrency',
          hideWhen: { field: 'negotiable', value: true },
          currencies: [
            { value: 'USD', label: '$ - USD' },
            { value: 'BRL', label: 'R$ - BRL' },
            { value: 'EUR', label: '€ - EUR' },
          ],
        },
        {
          name: 'negotiable',
          type: 'checkbox',
          label: this.translate.instant('service.form.negotiable'),
        },
      ]
    };
  }

  get priceData() {
    const s = this.service();
    if (!s) return undefined;
    return {
      negotiable: s.price == null,
      priceAmount: s.price?.price ?? null,
      priceCurrency: s.price?.currency ?? 'USD',
    };
  }

  savePrice = (data: any): Observable<any> => {
    const priceAmount = data.priceAmount != null && String(data.priceAmount).trim() !== ''
      ? Number(data.priceAmount) : null;
    const dto: UpdateServiceDto = {
      price: !data.negotiable && priceAmount != null
        ? { price: priceAmount, currency: data.priceCurrency || 'USD' }
        : undefined,
    };
    return this.serviceApiService.update(this.slug, dto).pipe(
      tap(updated => this.service.set(updated))
    );
  };

  // ── Section: Informações básicas ─────────────────────────────────────────

  get basicInfoFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'title',
          type: 'text',
          label: this.translate.instant('service.form.title'),
          appearance: 'fill',
          validators: [{ type: 'required' }, { type: 'maxLength', value: 100 }],
          hintNumber: 100,
        },
        {
          name: 'description',
          type: 'textarea',
          label: this.translate.instant('service.form.description'),
          appearance: 'fill',
          rows: 3,
          validators: [{ type: 'maxLength', value: 150 }],
          hintNumber: 150,
        },
        {
          name: 'additionalInfo',
          type: 'textarea',
          label: this.translate.instant('service.form.additionalInfo'),
          appearance: 'fill',
          rows: 4,
        },
      ]
    };
  }

  get basicInfoData() {
    const s = this.service();
    if (!s) return undefined;
    return { title: s.title, description: s.description ?? '', additionalInfo: s.additionalInfo ?? '' };
  }

  saveBasicInfo = (data: any): Observable<any> => {
    const dto: UpdateServiceDto = {
      title: data.title,
      description: data.description || undefined,
      additionalInfo: data.additionalInfo || undefined,
    };
    return this.serviceApiService.update(this.slug, dto).pipe(
      tap(updated => this.service.set(updated))
    );
  };

  // ── Section: Contato ──────────────────────────────────────────────────────

  get contactFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'contactPhone',
          type: 'text',
          label: this.translate.instant('service.form.contactPhone'),
          iconPrefix: 'phone',
          appearance: 'fill',
          hideLabel: true,
          validators: [{ type: 'maxLength', value: 50 }],
          hintNumber: 50,
        },
        {
          name: 'contactEmail',
          type: 'text',
          label: this.translate.instant('service.form.contactEmail'),
          iconPrefix: 'email',
          appearance: 'fill',
          hideLabel: true,
          validators: [{ type: 'maxLength', value: 255 }, { type: 'email' }],
          hintNumber: 255,
        },
      ]
    };
  }

  get contactData() {
    const s = this.service();
    if (!s) return undefined;
    return { contactPhone: s.contactPhone ?? '', contactEmail: s.contactEmail ?? '' };
  }

  saveContact = (data: any): Observable<any> => {
    const dto: UpdateServiceDto = {
      contactPhone: data.contactPhone || undefined,
      contactEmail: data.contactEmail || undefined,
    };
    return this.serviceApiService.update(this.slug, dto).pipe(
      tap(updated => this.service.set(updated))
    );
  };

  // ── Section: Visibilidade ─────────────────────────────────────────────────

  get visibilityFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'status',
          type: 'toggle-group',
          label: this.translate.instant('service.form.changeStatus'),
          options: [
            { value: 'ACTIVE', label: this.translate.instant('service.status.active') },
            { value: 'PAUSED', label: this.translate.instant('service.status.paused') },
          ],
        },
        {
          name: 'showProvider',
          type: 'checkbox',
          label: this.translate.instant('service.form.showProvider'),
          defaultValue: true,
        },
        {
          name: 'listedOnProfile',
          type: 'checkbox',
          label: this.translate.instant('service.form.listOnProfile'),
          defaultValue: true,
        },
      ]
    };
  }

  get visibilityData() {
    const s = this.service();
    if (!s) return undefined;
    return { status: s.status, showProvider: s.showProvider, listedOnProfile: s.listedOnProfile };
  }

  saveVisibility = (data: any): Observable<any> => {
    const dto: UpdateServiceDto = {
      status: data.status,
      showProvider: data.showProvider,
      listedOnProfile: data.listedOnProfile,
    };
    return this.serviceApiService.update(this.slug, dto).pipe(
      tap(updated => this.service.set(updated))
    );
  };

  // ── Common success ─────────────────────────────────────────────────────────

  onSectionSuccess = () => {
    this.snackBar.open(this.translate.instant('service.form.saveEdit'), 'Ok', { duration: 3000 });
  };

  // ── Photos ────────────────────────────────────────────────────────────────

  triggerPhotoUpload(): void {
    this.photoInput?.nativeElement.click();
  }

  onPhotoSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files?.[0]) return;
    const file = input.files[0];
    input.value = '';
    this.isUploadingPhoto = true;
    this.serviceApiService.uploadPhoto(this.slug, file).subscribe({
      next: (updated) => {
        this.service.set(updated);
        this.isUploadingPhoto = false;
        this.snackBar.open(this.translate.instant('service.form.photoSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isUploadingPhoto = false;
        this.snackBar.open(this.translate.instant('service.form.photoError'), 'Ok', { duration: 3000 });
      }
    });
  }

  onPhotoDrop(event: CdkDragDrop<string[]>): void {
    if (event.previousIndex === event.currentIndex) return;
    const count = this.service()!.photoUrls.length;
    const order = Array.from({ length: count }, (_, i) => i);
    moveItemInArray(order, event.previousIndex, event.currentIndex);
    this.serviceApiService.reorderPhotos(this.slug, order).subscribe({
      next: (updated) => this.service.set(updated),
      error: () => this.snackBar.open(this.translate.instant('service.form.photoError'), 'Ok', { duration: 3000 })
    });
  }

  removePhoto(index: number): void {
    this.serviceApiService.removePhotoByIndex(this.slug, index).subscribe({
      next: (updated) => {
        this.service.set(updated);
        this.snackBar.open(this.translate.instant('service.form.photoRemoved'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.snackBar.open(this.translate.instant('service.form.photoError'), 'Ok', { duration: 3000 });
      }
    });
  }

  // ── Location ──────────────────────────────────────────────────────────────

  saveAddress = (dto: any): Observable<any> => {
    const updateDto: UpdateServiceDto = dto.placeAliasName
      ? { placeAliasName: dto.placeAliasName }
      : { address: dto };
    return this.serviceApiService.update(this.slug, updateDto).pipe(
      tap((updated) => this.service.set(updated))
    );
  };

  get currentLocationLabel(): string | null {
    return this.service()?.addressFormatted ?? null;
  }
}
