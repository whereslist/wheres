import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { of } from 'rxjs';
import { PageConfigModel } from '../../../page/data-access/model/page-config.model';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { DynamicPageComponent } from '../../../page/ui/dynamic-page/dynamic-page.component';
import { ServiceProviderApiService } from '../../data-access/service-provider-api.service';
import { CategoryService } from '../../../category/data-access/category.service';
import { CountryService } from '../../../country/data-access/country.service';
import { RegionService } from '../../../region/data-access/region.service';
import { LocationSearchService } from '../../../address/data-access/location-search.service';
import { CreateServiceProviderDto } from '../../data-access/model/service-provider.model';
import { GeocodingService } from '../../../geocoding/data-access/geocoding.service';

@Component({
  selector: 'app-create-service-provider',
  imports: [DynamicPageComponent, TranslateModule],
  templateUrl: './create-service-provider.component.html',
  styleUrl: './create-service-provider.component.css'
})
export class CreateServiceProviderComponent {

  private api = inject(ServiceProviderApiService);
  private router = inject(Router);
  private snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);
  private categoryService = inject(CategoryService);
  private countryService = inject(CountryService);
  private regionService = inject(RegionService);
  private geocodingService = inject(GeocodingService);
  private locationSearchService = inject(LocationSearchService);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('serviceProvider.create.title'),
      description: this.translate.instant('serviceProvider.create.subtitle'),
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'displayName',
          type: 'text',
          label: this.translate.instant('serviceProvider.form.displayName'),
          iconPrefix: 'badge',
          appearance: 'fill',
          validators: [{ type: 'required' }, { type: 'maxLength', value: 100 }]
        },
        {
          name: 'bio',
          type: 'textarea',
          label: this.translate.instant('serviceProvider.form.description'),
          appearance: 'fill',
          validators: [{ type: 'maxLength', value: 300 }]
        },
        {
          name: 'category',
          type: 'autocomplete',
          label: this.translate.instant('createPlace.category'),
          iconPrefix: 'folder',
          appearance: 'fill',
          dataSource: {
            type: 'remote-search',
            search: (q: string) => this.categoryService.search(q)
          },
          trackBy: 'id',
          displayBy: 'name',
          validators: [{ type: 'required' }]
        },
        {
          name: 'country',
          type: 'autocomplete',
          label: this.translate.instant('createPlace.country'),
          iconPrefix: 'flag',
          appearance: 'fill',
          row: 'location-row',
          dataSource: { type: 'remote', load: () => this.countryService.listSupportedForLocation() },
          trackBy: 'countryCode',
          displayBy: 'name',
          validators: [{ type: 'required' }]
        },
        {
          name: 'region',
          type: 'autocomplete',
          label: this.translate.instant('createPlace.state'),
          iconPrefix: 'map',
          appearance: 'fill',
          row: 'location-row',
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
          validators: [{ type: 'required' }]
        },
        {
          name: 'location',
          type: 'text',
          label: this.translate.instant('serviceProvider.form.location'),
          iconPrefix: 'place',
          appearance: 'fill',
          placeholder: this.translate.instant('serviceProvider.form.locationPlaceholder'),
          validators: [{ type: 'required' }, { type: 'maxLength', value: 150 }]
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
          name: 'contactPhone',
          type: 'text',
          label: this.translate.instant('serviceProvider.form.contactPhone'),
          iconPrefix: 'phone',
          appearance: 'fill',
        },
        {
          name: 'contactEmail',
          type: 'text',
          label: this.translate.instant('serviceProvider.form.contactEmail'),
          iconPrefix: 'email',
          appearance: 'fill',
          validators: [{ type: 'email' }, { type: 'maxLength', value: 255 }]
        },
      ]
    };
  }

  private transformFormValue(formValue: Record<string, any>): CreateServiceProviderDto {
    const displayAddress = typeof formValue['location'] === 'string'
      ? formValue['location'].trim()
      : '';
    const locationData = formValue['locationData'];

    if (!displayAddress) {
      throw new Error(this.translate.instant('serviceProvider.form.selectValidLocation'));
    }

    let address: any | undefined;
    if (locationData && typeof locationData === 'object' && (locationData as any).featureType) {
      address = this.locationSearchService.buildAddressDto(
        locationData,
        formValue['country']?.countryCode,
        formValue['region']?.regionCode,
        displayAddress
      );
    }

    if (!address) {
      throw new Error(this.translate.instant('serviceProvider.form.selectValidLocation'));
    }

    const categoryId = formValue['category']?.id;
    if (!categoryId) {
      throw new Error(this.translate.instant('serviceProvider.form.selectCategory'));
    }

    return {
      name: formValue['displayName'],
      description: formValue['bio'] || undefined,
      categoryId,
      contactInfo: (formValue['contactPhone'] || formValue['contactEmail']) ? {
        phones: formValue['contactPhone'] ? [formValue['contactPhone']] : [],
        emails: formValue['contactEmail'] ? [formValue['contactEmail']] : [],
      } : undefined,
      address
    };
  }

  handleSubmit(formValue: Record<string, any>): void {
    let dto: CreateServiceProviderDto;
    try {
      dto = this.transformFormValue(formValue);
    } catch (e: any) {
      this.snackBar.open(e?.message || this.translate.instant('common.error'), 'Ok', { duration: 4000 });
      return;
    }

    this.api.create(dto).subscribe({
      next: (profile) => {
        this.snackBar.open(
          this.translate.instant('serviceProvider.create.success'), 'Ok', { duration: 3000 }
        );
        this.router.navigate(['/', profile.aliasName]);
      },
      error: (err) => {
        const msg = err?.status === 409
          ? this.translate.instant('serviceProvider.create.alreadyExists')
          : this.translate.instant('common.error');
        this.snackBar.open(msg, 'Ok', { duration: 4000 });
      }
    });
  }
}
