import { Component, inject } from '@angular/core';
import { Observable, of } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, Router } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { DynamicPageComponent } from '../../../page/ui/dynamic-page/dynamic-page.component';
import { PageConfigModel } from '../../../page/data-access/model/page-config.model';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { ProductService } from '../../data-access/product.service';
import { CreateProductDto } from '../../data-access/model/product.model';
import { CountryService } from '../../../country/data-access/country.service';
import { RegionService } from '../../../region/data-access/region.service';
import { LocationSearchService } from '../../../address/data-access/location-search.service';
import { LocationResult } from '../../../address/data-access/model/location-result';
import { NewAddressDto } from '../../../address/data-access/model/new-address.dto';

@Component({
  selector: 'app-product-create',
  imports: [DynamicPageComponent],
  templateUrl: './product-create.component.html',
  styleUrl: './product-create.component.css'
})
export class ProductCreateComponent {
  private productService = inject(ProductService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);
  private countryService = inject(CountryService);
  private regionService = inject(RegionService);
  private locationSearchService = inject(LocationSearchService);

  readonly ownerAlias = this.route.snapshot.queryParamMap.get('alias') ?? '';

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
          name: 'ownerAliasName',
          type: 'text',
          label: this.translate.instant('product.form.ownerAlias'),
          hideLabel: true,
          iconPrefix: 'person',
          appearance: 'fill',
          defaultValue: this.ownerAlias,
          validators: [
            { type: 'required' },
            { type: 'maxLength', value: 255 }
          ],
          hintNumber: 255,
        },
        {
          name: 'title',
          type: 'text',
          label: this.translate.instant('product.form.title'),
          hideLabel: true,
          iconPrefix: 'inventory_2',
          appearance: 'fill',
          validators: [
            { type: 'required' },
            { type: 'maxLength', value: 255 }
          ],
          hintNumber: 255,
        },
        {
          name: 'description',
          type: 'textarea',
          label: this.translate.instant('product.form.description'),
          hideLabel: true,
          iconPrefix: 'notes',
          appearance: 'fill',
          rows: 4,
        },
        {
          name: 'additionalInfo',
          type: 'textarea',
          label: this.translate.instant('product.form.additionalInfo'),
          hideLabel: true,
          iconPrefix: 'info_outline',
          appearance: 'fill',
          placeholder: this.translate.instant('product.form.additionalInfoPlaceholder'),
          rows: 4,
        },
        {
          name: 'price',
          type: 'money',
          label: this.translate.instant('product.form.price'),
          appearance: 'fill',
          priceControlName: 'priceAmount',
          currencyControlName: 'priceCurrency',
          currencies: [
            { value: 'BRL', label: 'R$ - BRL' },
            { value: 'USD', label: '$ - USD' },
            { value: 'EUR', label: '€ - EUR' }
          ],
          defaultValue: { price: '', currency: 'BRL' },
          hintText: this.translate.instant('product.form.negotiable'),
        },
        {
          name: 'condition',
          type: 'toggle-group',
          label: this.translate.instant('product.form.condition'),
          options: [
            { value: 'NEW', label: this.translate.instant('product.condition.new') },
            { value: 'USED', label: this.translate.instant('product.condition.used') }
          ],
          defaultValue: 'USED',
          validators: [{ type: 'required' }],
        },
        {
          name: 'country',
          type: 'autocomplete',
          label: this.translate.instant('createPlace.country'),
          iconPrefix: 'flag',
          appearance: 'fill',
          row: 'location-row',
          containerClass: 'field-container',
          dataSource: {
            type: 'remote',
            load: () => this.countryService.list()
          },
          trackBy: 'countryCode',
          displayBy: 'name',
          hintText: this.translate.instant('createPlace.locationHint'),
        },
        {
          name: 'region',
          type: 'autocomplete',
          label: this.translate.instant('createPlace.state'),
          iconPrefix: 'map',
          appearance: 'fill',
          row: 'location-row',
          disabled: true,
          dependsOn: 'country',
          dataSource: {
            type: 'remote',
            load: (dependencies?: { [key: string]: any }) => {
              const country = dependencies?.['country'];
              if (!country || !country.countryCode) return of([]);
              return this.regionService.listByCountry(country.countryCode);
            }
          },
          trackBy: 'regionShortCode',
          displayBy: 'name',
        },
        {
          name: 'location',
          type: 'autocomplete',
          label: this.translate.instant('product.form.location'),
          iconPrefix: 'place',
          appearance: 'fill',
          dependsOn: ['country', 'region'],
          disabled: true,
          placeholder: this.translate.instant('product.form.locationPlaceholder'),
          dataSource: {
            type: 'remote-search',
            search: (query: string, dependencies?: { [key: string]: any }) =>
              this.searchUnifiedLocations(query, dependencies)
          },
          trackBy: 'fullAddress',
          displayBy: 'fullAddress',
        },
        {
          name: 'contactPhone',
          type: 'text',
          label: this.translate.instant('product.form.contactPhone'),
          iconPrefix: 'phone',
          appearance: 'fill',
          validators: [{ type: 'maxLength', value: 50 }],
          hintNumber: 50,
        },
        {
          name: 'contactEmail',
          type: 'text',
          label: this.translate.instant('product.form.contactEmail'),
          iconPrefix: 'email',
          appearance: 'fill',
          validators: [
            { type: 'maxLength', value: 255 },
            { type: 'email' }
          ],
          hintNumber: 255,
        },
        {
          name: 'showSeller',
          type: 'checkbox',
          label: this.translate.instant('product.form.showSeller'),
          iconPrefix: 'visibility',
          defaultValue: true,
        },
        {
          name: 'listedOnProfile',
          type: 'checkbox',
          label: this.translate.instant('product.form.listOnProfile'),
          iconPrefix: 'list',
          defaultValue: true,
        },
      ]
    };
  }

  private searchUnifiedLocations(query: string, dependencies?: { [key: string]: any }): Observable<LocationResult[]> {
    const countryCodeAlpha2 = dependencies?.['country']?.countryCodeAlpha2;
    const regionShortCode = dependencies?.['region']?.regionShortCode;
    return this.locationSearchService.searchUnified(query, countryCodeAlpha2, regionShortCode);
  }

  public saveData = (data: any): Observable<any> => {
    const dto: CreateProductDto = this.transformFormData(data);
    return this.productService.create(dto);
  };

  private transformFormData(data: any): CreateProductDto {
    const location: LocationResult | null = data?.location ?? null;
    let placeAliasName: string | undefined;
    let addressDto: NewAddressDto | undefined;

    if (location) {
      if (location.isPlace && location.placeAliasName) {
        placeAliasName = location.placeAliasName;
      } else if (!location.isPlace && location.geocodingData) {
        const country = data?.country;
        const region = data?.region;
        addressDto = {
          ...location.geocodingData,
          countryCode: country?.countryCode ?? location.geocodingData?.countryCode,
          regionCode: region?.regionShortCode ?? location.geocodingData?.regionCode,
          latitude: location.latitude,
          longitude: location.longitude,
          formattedAddress: location.fullAddress,
        };
      }
    }

    const priceAmount = data.priceAmount != null && String(data.priceAmount).trim() !== ''
      ? Number(data.priceAmount)
      : null;

    return {
      ownerAliasName: data.ownerAliasName,
      title: data.title,
      description: data.description || undefined,
      additionalInfo: data.additionalInfo || undefined,
      price: priceAmount != null ? { price: priceAmount, currency: data.priceCurrency || 'BRL' } : undefined,
      condition: data.condition || 'USED',
      placeAliasName,
      address: addressDto,
      contactPhone: data.contactPhone || undefined,
      contactEmail: data.contactEmail || undefined,
      showSeller: data.showSeller ?? true,
      listedOnProfile: data.listedOnProfile ?? true,
      photoUrls: [],
    };
  }

  public onSuccess = () => {
    this.snackBar.open(this.translate.instant('createProduct.successMessage'), 'Ok');
    this.router.navigate(['/feed']);
  };
}
