import { Component, ElementRef, inject, OnInit, signal, ViewChild } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Observable, tap, map } from 'rxjs';
import { CdkDragDrop, DragDropModule, moveItemInArray } from '@angular/cdk/drag-drop';
import { ServiceProviderApiService } from '../../data-access/service-provider-api.service';
import { ServiceProviderProfileResponse } from '../../data-access/model/service-provider.model';
import { EditSectionComponent } from '../../../shared/ui/edit-section/edit-section.component';
import { EditAddressSectionComponent } from '../../../address/feature/edit-address-section/edit-address-section.component';
import { EditPhotoCardComponent } from '../../../shared/ui/edit-photo-card/edit-photo-card.component';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { CategoryService } from '../../../category/data-access/category.service';
import { CurrencyService } from '../../../shared/data-access/currency.service';

@Component({
  selector: 'app-edit-service-provider',
  imports: [
    EditSectionComponent,
    EditAddressSectionComponent,
    EditPhotoCardComponent,
    MatProgressSpinnerModule,
    MatButtonModule,
    MatIconModule,
    TranslateModule,
    DragDropModule,
  ],
  templateUrl: './edit-service-provider.component.html',
  styleUrl: './edit-service-provider.component.css'
})
export class EditServiceProviderComponent implements OnInit {
  @ViewChild('galleryInput') galleryInput!: ElementRef<HTMLInputElement>;

  private api = inject(ServiceProviderApiService);
  private router = inject(Router);
  private navigationService = inject(NavigationService);
  private route = inject(ActivatedRoute);
  private snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);
  private categoryService = inject(CategoryService);
  private currencyService = inject(CurrencyService);

  profile = signal<ServiceProviderProfileResponse | null>(null);
  isLoading = signal(true);
  isUploadingPhoto = signal(false);
  isUploadingGallery = signal(false);
  currencies: { value: string; label: string }[] = [];

  private aliasName!: string;

  ngOnInit(): void {
    const aliasName = this.route.snapshot.paramMap.get('aliasName');
    if (aliasName) {
      this.aliasName = aliasName;
      this.api.getByAliasName(this.aliasName).subscribe({
        next: (p) => {
          this.profile.set(p);
          this.isLoading.set(false);
        },
        error: () => {
          this.isLoading.set(false);
          this.snackBar.open(this.translate.instant('common.error'), 'Ok', { duration: 3000 });
          this.router.navigate(['/feed']);
        }
      });
    }
    this.currencyService.getCurrencies().pipe(
      map(currencies => currencies.map(c => ({ value: c.code, label: `${c.symbol} (${c.code})` })))
    ).subscribe(arr => this.currencies = arr);
  }

  onBack(): void {
    this.navigationService.back();
  }

  onSectionSuccess = () => {
    this.snackBar.open(this.translate.instant('serviceProvider.edit.saved'), 'Ok', { duration: 3000 });
  };

  // ── Profile photo ─────────────────────────────────────────────────────────

  onProfilePhotoSelected(file: File): void {
    this.isUploadingPhoto.set(true);
    this.api.uploadProfilePhoto(this.aliasName, file).subscribe({
      next: (updated) => {
        this.profile.set(updated);
        this.isUploadingPhoto.set(false);
        this.snackBar.open(this.translate.instant('serviceProvider.edit.photoSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isUploadingPhoto.set(false);
        this.snackBar.open(this.translate.instant('serviceProvider.edit.photoError'), 'Ok', { duration: 3000 });
      }
    });
  }

  // ── Gallery ───────────────────────────────────────────────────────────────

  triggerGalleryUpload(): void {
    this.galleryInput?.nativeElement.click();
  }

  onGalleryPhotoSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files?.[0]) return;
    const file = input.files[0];
    input.value = '';
    this.isUploadingGallery.set(true);
    this.api.uploadGalleryPhoto(this.aliasName, file).subscribe({
      next: (updated) => {
        this.profile.set(updated);
        this.isUploadingGallery.set(false);
        this.snackBar.open(this.translate.instant('serviceProvider.edit.photoSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isUploadingGallery.set(false);
        this.snackBar.open(this.translate.instant('serviceProvider.edit.photoError'), 'Ok', { duration: 3000 });
      }
    });
  }

  onGalleryDrop(event: CdkDragDrop<string[]>): void {
    if (event.previousIndex === event.currentIndex) return;
    const count = this.profile()!.galleryUrls.length;
    const order = Array.from({ length: count }, (_, i) => i);
    moveItemInArray(order, event.previousIndex, event.currentIndex);
    this.api.reorderGallery(this.aliasName, order).subscribe({
      next: (updated) => this.profile.set(updated),
      error: () => this.snackBar.open(this.translate.instant('serviceProvider.edit.photoError'), 'Ok', { duration: 3000 })
    });
  }

  removeGalleryPhoto(index: number): void {
    this.api.removeGalleryPhoto(this.aliasName, index).subscribe({
      next: (updated) => {
        this.profile.set(updated);
        this.snackBar.open(this.translate.instant('serviceProvider.edit.photoRemoved'), 'Ok', { duration: 3000 });
      },
      error: () => this.snackBar.open(this.translate.instant('serviceProvider.edit.photoError'), 'Ok', { duration: 3000 })
    });
  }

  // ── Basic info ────────────────────────────────────────────────────────────

  get basicInfoFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'name',
          type: 'text',
          label: this.translate.instant('serviceProvider.form.displayName'),
          iconPrefix: 'badge',
          appearance: 'outline',
          validators: [{ type: 'required' }, { type: 'maxLength', value: 100 }],
          hintNumber: 100,
        },
        {
          name: 'description',
          type: 'textarea',
          label: this.translate.instant('serviceProvider.form.description'),
          appearance: 'outline',
          rows: 3,
          validators: [{ type: 'maxLength', value: 300 }],
          hintNumber: 300,
        },
        {
          name: 'about',
          type: 'textarea',
          label: this.translate.instant('serviceProvider.form.about'),
          appearance: 'outline',
          rows: 5,
          validators: [{ type: 'maxLength', value: 2000 }],
          hintNumber: 2000,
        },
      ]
    };
  }

  currencies$ = this.currencyService.getCurrencies();

  get basicInfoData() {
    const p = this.profile();
    if (!p) return undefined;
    return {
      name: p.name,
      description: p.description ?? '',
      about: p.about ?? '',
    };
  }

  saveBasicInfo = (data: any): Observable<any> =>
    this.api.update(this.aliasName, {
      name: data.name,
      description: data.description || undefined,
      about: data.about || undefined,
    }).pipe(tap(updated => this.profile.set(updated)));

  // ── Price ─────────────────────────────────────────────────────────────────

  get priceFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'startingPrice',
          type: 'money',
          label: this.translate.instant('serviceProvider.form.startingPrice'),
          iconPrefix: 'attach_money',
          appearance: 'outline',
          validators: [{ type: 'min', value: 0 }],
          hintNumber: 2,
          priceControlName: 'startingPrice',
          currencyControlName: 'startingPriceCurrency',
          currencies: this.currencies,
        },
      ]
    };
  }

  get priceData() {
    const p = this.profile();
    if (!p) return undefined;
    return {
      startingPrice: p.startingPrice?.price ?? null,
      startingPriceCurrency: p.startingPrice?.currency ?? 'BRL',
    };
  }

  savePrice = (data: any): Observable<any> =>
    this.api.update(this.aliasName, {
      startingPrice: (data.startingPrice != null && data.startingPrice !== '' && data.startingPriceCurrency)
        ? { price: Number(data.startingPrice), currency: data.startingPriceCurrency }
        : undefined,
    }).pipe(tap(updated => this.profile.set(updated)));

  // ── Tags ──────────────────────────────────────────────────────────────────

  get tagsFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'tags',
          type: 'chip-list',
          label: this.translate.instant('serviceProvider.form.tags'),
          appearance: 'outline',
          maxItems: 5,
          placeholder: this.translate.instant('form.chipPlaceholder'),
        },
      ]
    };
  }

  get tagsData() {
    const p = this.profile();
    if (!p) return undefined;
    return { tags: p.tags ?? [] };
  }

  saveTags = (data: any): Observable<any> =>
    this.api.update(this.aliasName, { tags: data.tags ?? [] }).pipe(
      tap(updated => this.profile.set(updated))
    );

  // ── Category ──────────────────────────────────────────────────────────────

  get categoryFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'category',
          type: 'autocomplete',
          label: this.translate.instant('serviceProvider.form.category'),
          iconPrefix: 'category',
          appearance: 'outline',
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
    const p = this.profile();
    if (!p) return undefined;
    return { category: p.categoryName ? { id: null, name: p.categoryName } : null };
  }

  saveCategory = (data: any): Observable<any> =>
    this.api.update(this.aliasName, { categoryId: data.category?.id ?? undefined }).pipe(
      tap(updated => this.profile.set(updated))
    );

  // ── Experience & Languages ─────────────────────────────────────────────────

  get experienceFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'experienceYears',
          type: 'number',
          label: this.translate.instant('serviceProvider.form.experienceYears'),
          iconPrefix: 'work_history',
          appearance: 'outline',
          validators: [{ type: 'min', value: 0 }, { type: 'max', value: 60 }],
        },
        {
          name: 'languages',
          type: 'toggle-group',
          label: this.translate.instant('serviceProvider.form.languages'),
          appearance: 'outline',
          validators: [{ type: 'maxLength', value: 10 }],
        },
      ]
    };
  }

  get experienceData() {
    const p = this.profile();
    if (!p) return undefined;
    return { experienceYears: p.experienceYears ?? null, languages: p.languages ?? [] };
  }

  saveExperience = (data: any): Observable<any> =>
    this.api.update(this.aliasName, {
      experienceYears: data.experienceYears != null && data.experienceYears !== '' ? Number(data.experienceYears) : undefined,
      languages: data.languages ?? [],
    }).pipe(tap(updated => this.profile.set(updated)));

  // ── Availability ──────────────────────────────────────────────────────────

  get availabilityFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'availabilityNote',
          type: 'textarea',
          label: this.translate.instant('serviceProvider.form.availabilityNote'),
          iconPrefix: 'event_available',
          appearance: 'outline',
          rows: 2,
          validators: [{ type: 'maxLength', value: 300 }],
          hintNumber: 300,
        },
        {
          name: 'responseTimeNote',
          type: 'textarea',
          label: this.translate.instant('serviceProvider.form.responseTimeNote'),
          iconPrefix: 'schedule_send',
          appearance: 'outline',
          rows: 2,
          validators: [{ type: 'maxLength', value: 200 }],
          hintNumber: 200,
        },
      ]
    };
  }

  get availabilityData() {
    const p = this.profile();
    if (!p) return undefined;
    return {
      availabilityNote: p.availabilityNote ?? '',
      responseTimeNote: p.responseTimeNote ?? '',
    };
  }

  saveAvailability = (data: any): Observable<any> =>
    this.api.update(this.aliasName, {
      availabilityNote: data.availabilityNote || undefined,
      responseTimeNote: data.responseTimeNote || undefined,
    }).pipe(tap(updated => this.profile.set(updated)));

  // ── Contact ───────────────────────────────────────────────────────────────

  get contactFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'phones',
          type: 'chip-list',
          label: this.translate.instant('serviceProvider.form.contactPhone'),
          iconPrefix: 'phone',
          appearance: 'outline',
          placeholder: this.translate.instant('form.chipPlaceholder'),
        },
        {
          name: 'emails',
          type: 'chip-list',
          label: this.translate.instant('serviceProvider.form.contactEmail'),
          iconPrefix: 'email',
          appearance: 'outline',
          placeholder: this.translate.instant('form.chipPlaceholder'),
        },
      ]
    };
  }

  get contactData() {
    const p = this.profile();
    if (!p) return undefined;
    return { phones: p.contactInfo?.phones ?? [], emails: p.contactInfo?.emails ?? [] };
  }

  saveContact = (data: any): Observable<any> =>
    this.api.update(this.aliasName, {
      contactInfo: { phones: data.phones ?? [], emails: data.emails ?? [] },
    }).pipe(tap(updated => this.profile.set(updated)));

  // ── Address ───────────────────────────────────────────────────────────────

  saveAddress = (dto: any): Observable<any> =>
    this.api.update(this.aliasName, { address: dto.address ?? dto }).pipe(
      tap(updated => this.profile.set(updated))
    );

  get currentLocationLabel(): string | null {
    return this.profile()?.address?.displayAddress ?? this.profile()?.address?.formattedAddress ?? null;
  }
}
