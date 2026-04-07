import { Component, inject } from '@angular/core';
import { Observable, throwError, of } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PageConfigModel } from '../../../page/data-access/model/page-config.model';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { DynamicPageComponent } from '../../../page/ui/dynamic-page/dynamic-page.component';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { ProductService } from '../../data-access/product.service';
import { CreateProductDto, Furnished, ProductCategory } from '../../data-access/model/product.model';
import { CountryService } from '../../../country/data-access/country.service';
import { RegionService } from '../../../region/data-access/region.service';
import { LocationSearchService } from '../../../address/data-access/location-search.service';
import { GeocodingService } from '../../../geocoding/data-access/geocoding.service';

@Component({
  selector: 'app-product-create',
  imports: [DynamicPageComponent, TranslateModule],
  templateUrl: './product-create.component.html',
  styleUrl: './product-create.component.css'
})
export class ProductCreateComponent {

  private countryService = inject(CountryService);
  private regionService = inject(RegionService);
  private geocodingService = inject(GeocodingService);
  private locationSearchService = inject(LocationSearchService);
  private translate = inject(TranslateService);
  private productService = inject(ProductService);
  private navigationService = inject(NavigationService);
  private snackBar = inject(MatSnackBar);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('createProduct.title'),
      description: this.translate.instant('createProduct.subtitle'),
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'title',
          type: 'text',
          label: this.translate.instant('product.form.title'),
          iconPrefix: 'label',
          appearance: 'outline',
          validators: [{ type: 'required' }, { type: 'maxLength', value: 100 }],
          hintNumber: 100,
        },
        {
          name: 'type',
          type: 'toggle-group',
          label: this.translate.instant('product.form.type'),
          defaultValue: 'SALE',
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
          defaultValue: 'GENERAL',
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
          defaultValue: 'USED',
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
          defaultValue: 'PICKUP',
          hideWhen: { field: 'category', value: 'REAL_ESTATE' },
          options: [
            { value: 'PICKUP', label: this.translate.instant('product.deliveryType.pickup') },
            { value: 'DELIVERY', label: this.translate.instant('product.deliveryType.delivery') },
            { value: 'BOTH', label: this.translate.instant('product.deliveryType.both') },
          ],
        },
        // ── Real Estate fields ──
        {
          name: 'bedrooms',
          type: 'number',
          label: this.translate.instant('product.form.bedrooms'),
          iconPrefix: 'bed',
          appearance: 'outline',
          hideLabel: true,
          row: 'real-estate-row-1',
          showWhen: { field: 'category', value: 'REAL_ESTATE' },
        },
        {
          name: 'bathrooms',
          type: 'number',
          label: this.translate.instant('product.form.bathrooms'),
          iconPrefix: 'bathtub',
          appearance: 'outline',
          hideLabel: true,
          row: 'real-estate-row-1',
          showWhen: { field: 'category', value: 'REAL_ESTATE' },
        },
        {
          name: 'areaM2',
          type: 'number',
          label: this.translate.instant('product.form.areaM2'),
          iconPrefix: 'square_foot',
          appearance: 'outline',
          hideLabel: true,
          row: 'real-estate-row-2',
          showWhen: { field: 'category', value: 'REAL_ESTATE' },
        },
        {
          name: 'parkingSpots',
          type: 'number',
          label: this.translate.instant('product.form.parkingSpots'),
          iconPrefix: 'local_parking',
          appearance: 'outline',
          hideLabel: true,
          row: 'real-estate-row-2',
          showWhen: { field: 'category', value: 'REAL_ESTATE' },
        },
        {
          name: 'furnished',
          type: 'toggle-group',
          label: this.translate.instant('product.form.furnished'),
          showWhen: { field: 'category', value: 'REAL_ESTATE' },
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
          showWhen: { field: 'category', value: 'REAL_ESTATE' },
        },
        // ── Vehicle fields ──
        {
          name: 'vehicleYear',
          type: 'number',
          label: this.translate.instant('product.form.vehicleYear'),
          iconPrefix: 'calendar_today',
          appearance: 'outline',
          hideLabel: true,
          row: 'vehicle-row',
          showWhen: { field: 'category', value: 'VEHICLES' },
        },
        {
          name: 'mileageKm',
          type: 'number',
          label: this.translate.instant('product.form.mileageKm'),
          iconPrefix: 'speed',
          appearance: 'outline',
          hideLabel: true,
          row: 'vehicle-row',
          showWhen: { field: 'category', value: 'VEHICLES' },
        },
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
        {
          name: 'description',
          type: 'textarea',
          label: this.translate.instant('product.form.description'),
          iconPrefix: 'notes',
          appearance: 'outline',
          rows: 2,
          validators: [{ type: 'maxLength', value: 150 }],
          hintNumber: 150,
        },
        {
          name: 'additionalInfo',
          type: 'textarea',
          label: this.translate.instant('product.form.additionalInfo'),
          iconPrefix: 'info_outline',
          appearance: 'outline',
          rows: 4,
        },
        {
          name: 'locationMode',
          type: 'toggle-group',
          label: this.translate.instant('locationSelector.modeLabel'),
          defaultValue: 'address',
          options: [
            { value: 'address', label: this.translate.instant('locationSelector.modeAddress') },
            { value: 'place', label: this.translate.instant('locationSelector.modePlace') },
          ],
        },
        {
          name: 'place',
          type: 'autocomplete',
          label: this.translate.instant('locationSelector.placeFieldLabel'),
          iconPrefix: 'store',
          appearance: 'outline',
          placeholder: this.translate.instant('locationSelector.placeFieldPlaceholder'),
          dataSource: {
            type: 'remote-search',
            search: (query: string) => this.locationSearchService.searchRegisteredPlaces(query),
          },
          trackBy: 'placeAliasName',
          displayBy: 'fullAddress',
          showWhen: { field: 'locationMode', value: 'place' }
        },
        {
          name: 'country',
          type: 'autocomplete',
          label: this.translate.instant('createPlace.country'),
          iconPrefix: 'flag',
          appearance: 'outline',
          row: 'location-row',
          showWhen: { field: 'locationMode', value: 'address' },
          dataSource: { type: 'remote', load: () => this.countryService.listSupportedForLocation() },
          trackBy: 'countryCode',
          displayBy: 'name',
          hintText: this.translate.instant('createPlace.locationHint'),
        },
        {
          name: 'region',
          type: 'autocomplete',
          label: this.translate.instant('createPlace.state'),
          iconPrefix: 'map',
          appearance: 'outline',
          row: 'location-row',
          showWhen: { field: 'locationMode', value: 'address' },
          dependsOn: 'country',
          dataSource: {
            type: 'remote',
            load: (deps?: { [key: string]: any }) => {
              const c = deps?.['country'];
              if (!c?.countryCode) return of([]);
              return this.regionService.listByCountry(c.countryCode);
            },
          },
          trackBy: 'regionShortCode',
          displayBy: 'name',
        },
        {
          name: 'location',
          type: 'text',
          label: this.translate.instant('product.form.location'),
          iconPrefix: 'place',
          appearance: 'outline',
          showWhen: { field: 'locationMode', value: 'address' },
          placeholder: this.translate.instant('product.form.locationPlaceholder'),
          validators: [{ type: 'maxLength', value: 150 }],
          hintNumber: 150,
        },
        {
          name: 'locationData',
          type: 'text',
          label: 'locationData',
          hide: true
        },
        {
          name: 'locationPicker',
          type: 'map',
          label: this.translate.instant('createPlace.findOnMap'),
          showWhen: { field: 'locationMode', value: 'address' },
          dataSource: {
            type: 'reverse-geocode',
            search: (lng: number, lat: number) =>
              this.geocodingService.reverseGeocoding(
                lng, lat,
                undefined,
                'country,region,postcode,district,place,locality,neighborhood,street,address',
                this.locationSearchService.getLanguage()
              )
          },
          mapUpdateFields: {
            fullAddress: 'locationData',
          }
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

  public saveData = (data: any): Observable<any> => {
    try {
      const dto = this.transformFormData(data);
      return this.productService.create(dto);
    } catch (err) {
      return throwError(() => err);
    }
  };

  public onSuccess = () => {
    this.snackBar.open(this.translate.instant('createProduct.successMessage'), 'Ok');
    this.navigationService.navigate('/feed');
  };

  private transformFormData(data: any): CreateProductDto {
    const locationMode = data?.locationMode === 'place' ? 'place' : 'address';
    if (locationMode === 'place') {
      const selectedPlace = data?.place;
      if (!selectedPlace || typeof selectedPlace !== 'object' || !selectedPlace.isPlace || !selectedPlace.placeAliasName) {
        throw new Error(this.translate.instant('locationSelector.selectValidPlace'));
      }

      const priceAmount = data.priceAmount != null && String(data.priceAmount).trim() !== ''
        ? Number(data.priceAmount)
        : null;

      return {
        title: data.title,
        description: data.description || undefined,
        additionalInfo: data.additionalInfo || undefined,
        price: !data.negotiable && priceAmount != null
          ? { price: priceAmount, currency: data.priceCurrency || 'USD' }
          : undefined,
        type: data.type || 'SALE',
        priceUnit: data.type === 'RENT' ? (data.priceUnit || 'MONTHLY') : undefined,
        category: (data.category || 'GENERAL') as ProductCategory,
        condition: data.category === 'REAL_ESTATE' ? undefined : (data.condition || 'USED'),
        deliveryType: data.category === 'REAL_ESTATE' ? undefined : (data.deliveryType || 'PICKUP'),
        bedrooms: data.category === 'REAL_ESTATE' && data.bedrooms != null ? Number(data.bedrooms) : undefined,
        bathrooms: data.category === 'REAL_ESTATE' && data.bathrooms != null ? Number(data.bathrooms) : undefined,
        areaM2: data.category === 'REAL_ESTATE' && data.areaM2 != null ? Number(data.areaM2) : undefined,
        parkingSpots: data.category === 'REAL_ESTATE' && data.parkingSpots != null ? Number(data.parkingSpots) : undefined,
        furnished: data.category === 'REAL_ESTATE' && data.furnished ? data.furnished as Furnished : undefined,
        petFriendly: data.category === 'REAL_ESTATE' ? (data.petFriendly ?? false) : undefined,
        vehicleYear: data.category === 'VEHICLES' && data.vehicleYear != null ? Number(data.vehicleYear) : undefined,
        mileageKm: data.category === 'VEHICLES' && data.mileageKm != null ? Number(data.mileageKm) : undefined,
        placeAliasName: selectedPlace.placeAliasName,
        contactInfo: (data.contactPhone || data.contactEmail) ? {
          phones: data.contactPhone ? [data.contactPhone] : [],
          emails: data.contactEmail ? [data.contactEmail] : [],
        } : undefined,
        showSeller: data.showSeller ?? true,
        listedOnProfile: data.listedOnProfile ?? true,
        photoUrls: [],
      };
    }

    const countryCode = data?.country?.countryCode;
    const regionCode = data?.region?.regionCode;
    const displayAddress = typeof data?.location === 'string' ? data.location.trim() : '';
    const locationData = data?.locationData;
    let addressDto: any | undefined;

    if (!countryCode || !regionCode || !displayAddress) {
      throw new Error(this.translate.instant('product.form.selectValidLocation'));
    }

    if (locationData && typeof locationData === 'object' && (locationData as any).featureType) {
      addressDto = this.locationSearchService.buildAddressDto(
        locationData,
        countryCode,
        regionCode,
        displayAddress
      );
    }

    if (!addressDto) {
      throw new Error(this.translate.instant('product.form.selectValidLocation'));
    }

    const priceAmount = data.priceAmount != null && String(data.priceAmount).trim() !== ''
      ? Number(data.priceAmount)
      : null;

    return {
      title: data.title,
      description: data.description || undefined,
      additionalInfo: data.additionalInfo || undefined,
      price: !data.negotiable && priceAmount != null
        ? { price: priceAmount, currency: data.priceCurrency || 'USD' }
        : undefined,
      type: data.type || 'SALE',
      priceUnit: data.type === 'RENT' ? (data.priceUnit || 'MONTHLY') : undefined,
      category: (data.category || 'GENERAL') as ProductCategory,
      condition: data.category === 'REAL_ESTATE' ? undefined : (data.condition || 'USED'),
      deliveryType: data.category === 'REAL_ESTATE' ? undefined : (data.deliveryType || 'PICKUP'),
      // Real Estate fields
      bedrooms: data.category === 'REAL_ESTATE' && data.bedrooms != null ? Number(data.bedrooms) : undefined,
      bathrooms: data.category === 'REAL_ESTATE' && data.bathrooms != null ? Number(data.bathrooms) : undefined,
      areaM2: data.category === 'REAL_ESTATE' && data.areaM2 != null ? Number(data.areaM2) : undefined,
      parkingSpots: data.category === 'REAL_ESTATE' && data.parkingSpots != null ? Number(data.parkingSpots) : undefined,
      furnished: data.category === 'REAL_ESTATE' && data.furnished ? data.furnished as Furnished : undefined,
      petFriendly: data.category === 'REAL_ESTATE' ? (data.petFriendly ?? false) : undefined,
      // Vehicle fields
      vehicleYear: data.category === 'VEHICLES' && data.vehicleYear != null ? Number(data.vehicleYear) : undefined,
      mileageKm: data.category === 'VEHICLES' && data.mileageKm != null ? Number(data.mileageKm) : undefined,
      address: addressDto,
      contactInfo: (data.contactPhone || data.contactEmail) ? {
        phones: data.contactPhone ? [data.contactPhone] : [],
        emails: data.contactEmail ? [data.contactEmail] : [],
      } : undefined,
      showSeller: data.showSeller ?? true,
      listedOnProfile: data.listedOnProfile ?? true,
      photoUrls: [],
    };
  }
}
