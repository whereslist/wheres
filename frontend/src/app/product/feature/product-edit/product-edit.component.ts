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
import { ProductService } from '../../data-access/product.service';
import { Furnished, ProductCategory, ProductResponse, UpdateProductDto } from '../../data-access/model/product.model';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { PersonService } from '../../../person/data-access/person.service';
import { PlaceService } from '../../../place/data-access/place.service';
import { EventService } from '../../../event/data-access/event.service';
import { PlaceResponse } from '../../../place/data-access/place-response';
import { EventProfileResponse } from '../../../event/data-access/model/event-profile-response';
import { NavigationService } from '../../../shared/data-access/navigation.service';

@Component({
  selector: 'app-product-edit',
  imports: [
    EditSectionComponent,
    EditAddressSectionComponent,
    MatProgressSpinnerModule,
    MatButtonModule,
    MatIconModule,
    TranslateModule,
    DragDropModule
  ],
  templateUrl: './product-edit.component.html',
  styleUrl: './product-edit.component.css'
})
export class ProductEditComponent implements OnInit {
  @ViewChild('photoInput') photoInput!: ElementRef<HTMLInputElement>;

  private productService = inject(ProductService);
  private personService = inject(PersonService);
  private placeService = inject(PlaceService);
  private eventService = inject(EventService);
  private navigationService = inject(NavigationService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);

  product = signal<ProductResponse | null>(null);
  isLoading = signal(true);
  isUploadingPhoto = false;
  private slug!: string;

  // ── Section: Perfil público ───────────────────────────────────────────────
  personAliasName = signal<string | null>(null);
  availablePlaces = signal<PlaceResponse[]>([]);
  availableEvents = signal<EventProfileResponse[]>([]);
  selectedOwnerAlias = signal<string | null>(null);
  isSavingOwnerAlias = signal(false);

  ngOnInit(): void {
    this.slug = this.route.snapshot.paramMap.get('slug') ?? '';
    this.productService.getBySlug(this.slug).subscribe({
      next: (p) => {
        this.product.set(p);
        this.selectedOwnerAlias.set(p.ownerAliasName);
        this.isLoading.set(false);
        this.loadOwnerOptions();
      },
      error: () => {
        this.isLoading.set(false);
        this.snackBar.open('Produto não encontrado.', 'Ok', { duration: 3000 });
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
    const current = this.product()?.ownerAliasName;
    if (!selected || selected === current) return;
    const personAlias = this.personAliasName();
    const ownerAliasName = selected === personAlias ? '' : selected;
    this.isSavingOwnerAlias.set(true);
    this.productService.update(this.slug, { ownerAliasName }).subscribe({
      next: (updated) => {
        this.product.set(updated);
        this.selectedOwnerAlias.set(updated.ownerAliasName);
        this.isSavingOwnerAlias.set(false);
        this.snackBar.open(this.translate.instant('product.edit.profileSaveSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isSavingOwnerAlias.set(false);
        this.snackBar.open(this.translate.instant('product.form.saveEdit'), 'Ok', { duration: 3000 });
      }
    });
  }

  isOwnerAliasDirty(): boolean {
    return this.selectedOwnerAlias() !== this.product()?.ownerAliasName;
  }

  onBack(): void {
    this.navigationService.back();
  }

  // ── Section: Tipo e condição ──────────────────────────────────────────────

  get listingFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'type',
          type: 'toggle-group',
          label: this.translate.instant('product.form.type'),
          options: [
            { value: 'SALE', label: this.translate.instant('product.type.sale') },
            { value: 'RENT', label: this.translate.instant('product.type.rent') },
            { value: 'OFFER', label: this.translate.instant('product.type.offer') },
          ],
          validators: [{ type: 'required' }],
        },
        {
          name: 'priceUnit',
          type: 'toggle-group',
          label: this.translate.instant('product.form.priceUnit'),
          defaultValue: 'TOTAL',
          disabled: true,
          enableWhen: { field: 'type', value: 'RENT' },
          hintText: this.translate.instant('product.form.priceUnitHint'),
          options: [
            { value: 'TOTAL', label: this.translate.instant('product.priceUnit.total') },
            { value: 'MONTHLY', label: this.translate.instant('product.priceUnit.monthly') },
            { value: 'DAILY', label: this.translate.instant('product.priceUnit.daily') },
            { value: 'HOURLY', label: this.translate.instant('product.priceUnit.hourly') },
          ],
        },
        {
          name: 'category',
          type: 'toggle-group',
          label: this.translate.instant('product.form.category'),
          options: [
            { value: 'GENERAL', label: this.translate.instant('product.category.general') },
            { value: 'ELECTRONICS', label: this.translate.instant('product.category.electronics') },
            { value: 'VEHICLES', label: this.translate.instant('product.category.vehicles') },
            { value: 'REAL_ESTATE', label: this.translate.instant('product.category.realEstate') },
            { value: 'CLOTHING', label: this.translate.instant('product.category.clothing') },
            { value: 'FURNITURE', label: this.translate.instant('product.category.furniture') },
            { value: 'SPORTS', label: this.translate.instant('product.category.sports') },
            { value: 'BOOKS_MEDIA', label: this.translate.instant('product.category.booksMedia') },
            { value: 'TOOLS', label: this.translate.instant('product.category.tools') },
            { value: 'FOOD', label: this.translate.instant('product.category.food') },
          ],
        },
        {
          name: 'condition',
          type: 'toggle-group',
          label: this.translate.instant('product.form.condition'),
          hideWhen: { field: 'category', value: 'REAL_ESTATE' },
          options: [
            { value: 'NEW', label: this.translate.instant('product.condition.new') },
            { value: 'USED', label: this.translate.instant('product.condition.used') },
          ],
        },
        {
          name: 'deliveryType',
          type: 'toggle-group',
          label: this.translate.instant('product.form.deliveryType'),
          hideWhen: { field: 'category', value: 'REAL_ESTATE' },
          options: [
            { value: 'PICKUP', label: this.translate.instant('product.deliveryType.pickup') },
            { value: 'DELIVERY', label: this.translate.instant('product.deliveryType.delivery') },
            { value: 'BOTH', label: this.translate.instant('product.deliveryType.both') },
          ],
        },
      ]
    };
  }

  get listingData() {
    const p = this.product();
    if (!p) return undefined;
    return {
      type: p.type,
      priceUnit: p.priceUnit ?? 'TOTAL',
      category: p.category ?? 'GENERAL',
      condition: p.condition,
      deliveryType: p.deliveryType ?? null,
    };
  }

  saveListing = (data: any): Observable<any> => {
    const dto: UpdateProductDto = {
      type: data.type,
      priceUnit: data.type === 'RENT' ? data.priceUnit : undefined,
      category: data.category as ProductCategory,
      condition: data.category === 'REAL_ESTATE' ? undefined : data.condition,
      deliveryType: data.category === 'REAL_ESTATE' ? undefined : (data.deliveryType || undefined),
    };
    return this.productService.update(this.slug, dto).pipe(
      tap(updated => this.product.set(updated))
    );
  };

  // ── Section: Campos especializados ────────────────────────────────────────

  get showRealEstateSection(): boolean {
    return this.product()?.category === 'REAL_ESTATE';
  }

  get showVehicleSection(): boolean {
    return this.product()?.category === 'VEHICLES';
  }

  get realEstateFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'bedrooms',
          type: 'number',
          label: this.translate.instant('product.form.bedrooms'),
          appearance: 'fill',
          row: 'realEstateDims',
        },
        {
          name: 'bathrooms',
          type: 'number',
          label: this.translate.instant('product.form.bathrooms'),
          appearance: 'fill',
          row: 'realEstateDims',
        },
        {
          name: 'areaM2',
          type: 'number',
          label: this.translate.instant('product.form.areaM2'),
          appearance: 'fill',
          row: 'realEstateDims2',
        },
        {
          name: 'parkingSpots',
          type: 'number',
          label: this.translate.instant('product.form.parkingSpots'),
          appearance: 'fill',
          row: 'realEstateDims2',
        },
        {
          name: 'furnished',
          type: 'toggle-group',
          label: this.translate.instant('product.form.furnished'),
          options: [
            { value: 'FURNISHED', label: this.translate.instant('product.furnished.furnished') },
            { value: 'UNFURNISHED', label: this.translate.instant('product.furnished.unfurnished') },
            { value: 'SEMI_FURNISHED', label: this.translate.instant('product.furnished.semiFurnished') },
          ],
        },
        {
          name: 'petFriendly',
          type: 'checkbox',
          label: this.translate.instant('product.form.petFriendly'),
        },
      ]
    };
  }

  get realEstateData() {
    const p = this.product();
    if (!p) return undefined;
    return {
      bedrooms: p.bedrooms ?? null,
      bathrooms: p.bathrooms ?? null,
      areaM2: p.areaM2 ?? null,
      parkingSpots: p.parkingSpots ?? null,
      furnished: p.furnished ?? null,
      petFriendly: p.petFriendly ?? false,
    };
  }

  saveRealEstate = (data: any): Observable<any> => {
    const dto: UpdateProductDto = {
      bedrooms: data.bedrooms != null ? Number(data.bedrooms) : undefined,
      bathrooms: data.bathrooms != null ? Number(data.bathrooms) : undefined,
      areaM2: data.areaM2 != null ? Number(data.areaM2) : undefined,
      parkingSpots: data.parkingSpots != null ? Number(data.parkingSpots) : undefined,
      furnished: data.furnished as Furnished || undefined,
      petFriendly: data.petFriendly ?? undefined,
    };
    return this.productService.update(this.slug, dto).pipe(
      tap(updated => this.product.set(updated))
    );
  };

  get vehicleFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'vehicleYear',
          type: 'number',
          label: this.translate.instant('product.form.vehicleYear'),
          appearance: 'fill',
        },
        {
          name: 'mileageKm',
          type: 'number',
          label: this.translate.instant('product.form.mileageKm'),
          appearance: 'fill',
        },
      ]
    };
  }

  get vehicleData() {
    const p = this.product();
    if (!p) return undefined;
    return { vehicleYear: p.vehicleYear ?? null, mileageKm: p.mileageKm ?? null };
  }

  saveVehicle = (data: any): Observable<any> => {
    const dto: UpdateProductDto = {
      vehicleYear: data.vehicleYear != null ? Number(data.vehicleYear) : undefined,
      mileageKm: data.mileageKm != null ? Number(data.mileageKm) : undefined,
    };
    return this.productService.update(this.slug, dto).pipe(
      tap(updated => this.product.set(updated))
    );
  };

  // ── Section: Preço ────────────────────────────────────────────────────────

  get priceFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'price',
          type: 'money',
          label: this.translate.instant('product.form.price'),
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
          label: this.translate.instant('product.form.negotiable'),
        },
      ]
    };
  }

  get priceData() {
    const p = this.product();
    if (!p) return undefined;
    return {
      negotiable: p.price == null,
      priceAmount: p.price?.price ?? null,
      priceCurrency: p.price?.currency ?? 'USD',
    };
  }

  savePrice = (data: any): Observable<any> => {
    const priceAmount = data.priceAmount != null && String(data.priceAmount).trim() !== ''
      ? Number(data.priceAmount) : null;
    const dto: UpdateProductDto = {
      price: !data.negotiable && priceAmount != null
        ? { price: priceAmount, currency: data.priceCurrency || 'USD' }
        : undefined,
    };
    return this.productService.update(this.slug, dto).pipe(
      tap(updated => this.product.set(updated))
    );
  };

  // ── Section: Informações básicas ─────────────────────────────────────────

  get basicInfoFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'title',
          type: 'text',
          label: this.translate.instant('product.form.title'),
          appearance: 'fill',
          validators: [{ type: 'required' }, { type: 'maxLength', value: 100 }],
          hintNumber: 100,
        },
        {
          name: 'description',
          type: 'textarea',
          label: this.translate.instant('product.form.description'),
          appearance: 'fill',
          rows: 3,
          validators: [{ type: 'maxLength', value: 150 }],
          hintNumber: 150,
        },
        {
          name: 'additionalInfo',
          type: 'textarea',
          label: this.translate.instant('product.form.additionalInfo'),
          appearance: 'fill',
          rows: 4,
        },
      ]
    };
  }

  get basicInfoData() {
    const p = this.product();
    if (!p) return undefined;
    return { title: p.title, description: p.description ?? '', additionalInfo: p.additionalInfo ?? '' };
  }

  saveBasicInfo = (data: any): Observable<any> => {
    const dto: UpdateProductDto = {
      title: data.title,
      description: data.description || undefined,
      additionalInfo: data.additionalInfo || undefined,
    };
    return this.productService.update(this.slug, dto).pipe(
      tap(updated => this.product.set(updated))
    );
  };

  // ── Section: Contato ──────────────────────────────────────────────────────

  get contactFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'contactPhone',
          type: 'text',
          label: this.translate.instant('product.form.contactPhone'),
          iconPrefix: 'phone',
          appearance: 'fill',
          hideLabel: true,
          validators: [{ type: 'maxLength', value: 50 }],
          hintNumber: 50,
        },
        {
          name: 'contactEmail',
          type: 'text',
          label: this.translate.instant('product.form.contactEmail'),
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
    const p = this.product();
    if (!p) return undefined;
    return { contactPhone: p.contactPhone ?? '', contactEmail: p.contactEmail ?? '' };
  }

  saveContact = (data: any): Observable<any> => {
    const dto: UpdateProductDto = {
      contactPhone: data.contactPhone || undefined,
      contactEmail: data.contactEmail || undefined,
    };
    return this.productService.update(this.slug, dto).pipe(
      tap(updated => this.product.set(updated))
    );
  };

  // ── Section: Visibilidade ─────────────────────────────────────────────────

  get visibilityFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'status',
          type: 'toggle-group',
          label: this.translate.instant('product.form.changeStatus'),
          options: [
            { value: 'ACTIVE', label: this.translate.instant('product.status.active') },
            { value: 'SOLD', label: this.translate.instant('product.status.sold') },
            { value: 'PAUSED', label: this.translate.instant('product.status.paused') },
          ],
        },
        {
          name: 'showSeller',
          type: 'checkbox',
          label: this.translate.instant('product.form.showSeller'),
          defaultValue: true,
        },
        {
          name: 'listedOnProfile',
          type: 'checkbox',
          label: this.translate.instant('product.form.listOnProfile'),
          defaultValue: true,
        },
      ]
    };
  }

  get visibilityData() {
    const p = this.product();
    if (!p) return undefined;
    return { status: p.status, showSeller: p.showSeller, listedOnProfile: p.listedOnProfile };
  }

  saveVisibility = (data: any): Observable<any> => {
    const dto: UpdateProductDto = {
      status: data.status,
      showSeller: data.showSeller,
      listedOnProfile: data.listedOnProfile,
    };
    return this.productService.update(this.slug, dto).pipe(
      tap(updated => this.product.set(updated))
    );
  };

  // ── Common success ─────────────────────────────────────────────────────────

  onSectionSuccess = () => {
    this.snackBar.open(this.translate.instant('product.form.saveEdit'), 'Ok', { duration: 3000 });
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
    this.productService.uploadPhoto(this.slug, file).subscribe({
      next: (updated) => {
        this.product.set(updated);
        this.isUploadingPhoto = false;
        this.snackBar.open(this.translate.instant('product.form.photoSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isUploadingPhoto = false;
        this.snackBar.open(this.translate.instant('product.form.photoError'), 'Ok', { duration: 3000 });
      }
    });
  }

  onPhotoDrop(event: CdkDragDrop<string[]>): void {
    if (event.previousIndex === event.currentIndex) return;
    const count = this.product()!.photoUrls.length;
    const order = Array.from({ length: count }, (_, i) => i);
    moveItemInArray(order, event.previousIndex, event.currentIndex);
    this.productService.reorderPhotos(this.slug, order).subscribe({
      next: (updated) => this.product.set(updated),
      error: () => this.snackBar.open(this.translate.instant('product.form.photoError'), 'Ok', { duration: 3000 })
    });
  }

  removePhoto(index: number): void {
    this.productService.removePhotoByIndex(this.slug, index).subscribe({
      next: (updated) => {
        this.product.set(updated);
        this.snackBar.open(this.translate.instant('product.form.photoRemoved'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.snackBar.open(this.translate.instant('product.form.photoError'), 'Ok', { duration: 3000 });
      }
    });
  }

  // ── Location ──────────────────────────────────────────────────────────────

  saveAddress = (dto: any): Observable<any> => {
    const updateDto: UpdateProductDto = dto.placeAliasName
      ? { placeAliasName: dto.placeAliasName }
      : { address: dto.address ?? dto };
    return this.productService.update(this.slug, updateDto).pipe(
      tap((updated) => this.product.set(updated))
    );
  };

  get currentLocationLabel(): string | null {
    return this.product()?.addressFormatted ?? null;
  }
}
