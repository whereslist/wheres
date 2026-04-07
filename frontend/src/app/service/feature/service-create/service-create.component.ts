import { Component, inject } from '@angular/core';
import { Observable, throwError, of } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PageConfigModel } from '../../../page/data-access/model/page-config.model';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { DynamicPageComponent } from '../../../page/ui/dynamic-page/dynamic-page.component';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { ServiceApiService } from '../../data-access/service-api.service';
import { CreateServiceDto } from '../../data-access/model/service.model';
import { CountryService } from '../../../country/data-access/country.service';
import { RegionService } from '../../../region/data-access/region.service';
import { LocationSearchService } from '../../../address/data-access/location-search.service';
import { CategoryService } from '../../../category/data-access/category.service';
import { GeocodingService } from '../../../geocoding/data-access/geocoding.service';

@Component({
  selector: 'app-service-create',
  imports: [DynamicPageComponent, TranslateModule],
  templateUrl: './service-create.component.html',
  styleUrl: './service-create.component.css'
})
export class ServiceCreateComponent {

  private countryService = inject(CountryService);
  private regionService = inject(RegionService);
  private geocodingService = inject(GeocodingService);
  private locationSearchService = inject(LocationSearchService);
  private categoryService = inject(CategoryService);
  private translate = inject(TranslateService);
  private serviceApiService = inject(ServiceApiService);
  private navigationService = inject(NavigationService);
  private snackBar = inject(MatSnackBar);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('createService.title'),
      description: this.translate.instant('createService.subtitle'),
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'title',
          type: 'text',
          label: this.translate.instant('service.form.title'),
          iconPrefix: 'room_service',
          appearance: 'outline',
          validators: [{ type: 'required' }, { type: 'maxLength', value: 100 }],
          hintNumber: 100,
        },
        {
          name: 'priceUnit',
          type: 'toggle-group',
          label: this.translate.instant('service.form.priceUnit'),
          defaultValue: 'HOURLY',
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
          defaultValue: 'ON_SITE',
          options: [
            { value: 'ON_SITE', label: this.translate.instant('service.modality.inPerson') },
            { value: 'REMOTE', label: this.translate.instant('service.modality.remote') },
            { value: 'BOTH', label: this.translate.instant('service.modality.both') },
          ],
          validators: [{ type: 'required' }],
        },
        {
          name: 'category',
          type: 'autocomplete',
          label: this.translate.instant('service.form.category'),
          iconPrefix: 'category',
          appearance: 'outline',
          dataSource: {
            type: 'remote-search',
            search: (query: string) => this.categoryService.search(query),
          },
          trackBy: 'id',
          displayBy: 'name',
        },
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
        {
          name: 'description',
          type: 'textarea',
          label: this.translate.instant('service.form.description'),
          iconPrefix: 'notes',
          appearance: 'outline',
          rows: 2,
          validators: [{ type: 'maxLength', value: 150 }],
          hintNumber: 150,
        },
        {
          name: 'additionalInfo',
          type: 'textarea',
          label: this.translate.instant('service.form.additionalInfo'),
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
          label: this.translate.instant('service.form.location'),
          iconPrefix: 'place',
          appearance: 'outline',
          showWhen: { field: 'locationMode', value: 'address' },
          placeholder: this.translate.instant('service.form.locationPlaceholder'),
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

  public saveData = (data: any): Observable<any> => {
    try {
      const dto = this.transformFormData(data);
      return this.serviceApiService.create(dto);
    } catch (err) {
      return throwError(() => err);
    }
  };

  public onSuccess = () => {
    this.snackBar.open(this.translate.instant('createService.successMessage'), 'Ok');
    this.navigationService.navigate('/feed');
  };

  private transformFormData(data: any): CreateServiceDto {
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
        priceUnit: data.priceUnit || 'HOURLY',
        mode: data.mode || 'ON_SITE',
        categoryId: data.category?.id ?? undefined,
        placeAliasName: selectedPlace.placeAliasName,
        contactInfo: (data.contactPhone || data.contactEmail) ? {
          phones: data.contactPhone ? [data.contactPhone] : [],
          emails: data.contactEmail ? [data.contactEmail] : [],
        } : undefined,
        showProvider: data.showProvider ?? true,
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
      throw new Error(this.translate.instant('service.form.selectValidLocation'));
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
      throw new Error(this.translate.instant('service.form.selectValidLocation'));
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
      priceUnit: data.priceUnit || 'HOURLY',
      mode: data.mode || 'ON_SITE',
      categoryId: data.category?.id ?? undefined,
      address: addressDto,
      contactInfo: (data.contactPhone || data.contactEmail) ? {
        phones: data.contactPhone ? [data.contactPhone] : [],
        emails: data.contactEmail ? [data.contactEmail] : [],
      } : undefined,
      showProvider: data.showProvider ?? true,
      listedOnProfile: data.listedOnProfile ?? true,
      photoUrls: [],
    };
  }
}
