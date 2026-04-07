import { Component, inject } from '@angular/core';
import { NewPlaceDto } from '../../data-access/new-place.dto';
import { PlaceService } from '../../data-access/place.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PageConfigModel } from "../../../page/data-access/model/page-config.model";
import { FormConfigModel } from "../../../form/data-access/model/form-config.model";
import { Observable, of, throwError } from "rxjs";
import { DynamicPageComponent } from "../../../page/ui/dynamic-page/dynamic-page.component";
import { CategoryService } from "../../../category/data-access/category.service";
import { CountryService } from "../../../country/data-access/country.service";
import { GeocodingService } from "../../../geocoding/data-access/geocoding.service";
import { RegionService } from "../../../region/data-access/region.service";
import { NewAddressDto } from "../../../address/data-access/model/new-address.dto";
import { LocationSearchService } from "../../../address/data-access/location-search.service";
import { TranslateService } from "@ngx-translate/core";

@Component({
  selector: 'app-create-place',
  imports: [
    DynamicPageComponent
  ],
  templateUrl: './create-place.component.html',
  styleUrl: './create-place.component.css'
})
export class CreatePlaceComponent {

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('createPlace.title'),
      description: this.translate.instant('createPlace.subtitle'),
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'name',
          type: 'text',
          label: this.translate.instant('createPlace.placeName'),
          appearance: 'outline',
          iconPrefix: 'home',
          validators: [
            { type: 'required' },
            { type: 'maxLength', value: 60 }
          ],
          hintNumber: 60,
        },
        {
          name: 'description',
          type: 'textarea',
          label: this.translate.instant('createPlace.description'),
          iconPrefix: 'description',
          appearance: 'outline',
          rows: 2,
          validators: [
            { type: 'maxLength', value: 150 }
          ],
          hintNumber: 150,
        },
        {
          name: 'category',
          type: 'autocomplete',
          label: this.translate.instant('createPlace.category'),
          iconPrefix: 'folder',
          appearance: 'outline',
          dataSource: {
            type: 'remote-search',
            search: (q: string) => this.categoryService.search(q)
          },
          trackBy: 'id',
          displayBy: 'name',
          validators: [
            { type: 'required' }
          ]
        },
        {
          name: 'locationMode',
          type: 'toggle-group',
          label: this.translate.instant('locationSelector.modeLabel'),
          defaultValue: 'address',
          options: [
            { value: 'address', label: this.translate.instant('locationSelector.modeAddress') },
            { value: 'place', label: this.translate.instant('locationSelector.modePlace') }
          ]
        },
        {
          name: 'parentPlace',
          type: 'autocomplete',
          label: this.translate.instant('locationSelector.placeFieldLabel'),
          iconPrefix: 'store',
          appearance: 'outline',
          placeholder: this.translate.instant('locationSelector.placeFieldPlaceholder'),
          dataSource: {
            type: 'remote-search',
            search: (query: string) => this.locationSearchService.searchRegisteredPlaces(query)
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
          row: 'address-row',
          containerClass: 'field-container',
          showWhen: { field: 'locationMode', value: 'address' },
          dataSource: {
            type: 'remote',
            load: () => this.countryService.listSupportedForLocation()
          },
          trackBy: 'countryCode',
          displayBy: 'name',
          hintText: this.translate.instant('createPlace.locationHint')
        },
        {
          name: 'region',
          type: 'autocomplete',
          label: this.translate.instant('createPlace.state'),
          iconPrefix: 'map',
          appearance: 'outline',
          row: 'address-row',
          showWhen: { field: 'locationMode', value: 'address' },
          dependsOn: 'country',
          dataSource: {
            type: 'remote',
            load: (dependencies?: { [key: string]: any }) => {
              const country = dependencies?.['country'];
              if (!country || !country.countryCode) {
                return of([]);
              }
              return this.regionService.listByCountry(country.countryCode);
            }
          },
          trackBy: 'regionShortCode',
          displayBy: 'name'
        },
        {
          name: 'location',
          type: 'text',
          label: this.translate.instant('createPlace.location'),
          iconPrefix: 'place',
          appearance: 'outline',
          showWhen: { field: 'locationMode', value: 'address' },
          placeholder: this.translate.instant('createPlace.locationPlaceholder'),
          validators: [{ type: 'maxLength', value: 150 }],
          hintText: this.translate.instant('createPlace.locationHint')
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
          name: 'isCommercial',
          type: 'checkbox',
          label: this.translate.instant('createPlace.isCommercial'),
          iconPrefix: 'storefront'
        },
        {
          name: 'isMobile',
          type: 'checkbox',
          label: this.translate.instant('createPlace.isMobile'),
          iconPrefix: 'directions_bus'
        },
        {
          name: 'isNature',
          type: 'checkbox',
          label: this.translate.instant('createPlace.isNature'),
          iconPrefix: 'park'
        },
        {
          name: 'isResidence',
          type: 'checkbox',
          label: this.translate.instant('createPlace.isResidence'),
          iconPrefix: 'house'
        },
        {
          name: 'isPublicSpace',
          type: 'checkbox',
          label: this.translate.instant('createPlace.isPublic'),
          iconPrefix: 'location_city'
        }
      ]
    };
  }

  private placeService = inject(PlaceService);
  private categoryService = inject(CategoryService);
  private geocodingService = inject(GeocodingService);
  private countryService = inject(CountryService);
  private regionService = inject(RegionService);
  private locationSearchService = inject(LocationSearchService);
  private navigationService = inject(NavigationService);
  private _snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);

  public saveData = (data: any): Observable<any> => {
    try {
      const placeDto: NewPlaceDto = this.transformFormData(data);
      return this.placeService.create(placeDto);
    } catch (err) {
      return throwError(() => err);
    }
  };

  /**
   * `location` is the user-facing display address text.
   * `locationData` is the geocoded payload filled by the map picker (contains lat/lon).
   */
  private transformFormData(data: any): NewPlaceDto {
    const locationMode = data?.locationMode === 'place' ? 'place' : 'address';

    if (locationMode === 'place') {
      const parentPlace = data?.parentPlace;
      if (!parentPlace || typeof parentPlace !== 'object' || !parentPlace.isPlace || !parentPlace.placeAliasName) {
        throw new Error(this.translate.instant('locationSelector.selectValidPlace'));
      }

      return {
        name: data.name,
        description: data.description,
        category: data.category,
        parentPlaceAliasName: parentPlace.placeAliasName,
        isCommercial: !!data.isCommercial,
        isMobile: !!data.isMobile,
        isNature: !!data.isNature,
        isResidence: !!data.isResidence,
        isPublicSpace: !!data.isPublicSpace
      };
    }

    const countryCode = data?.country?.countryCode;
    const regionCode = data?.region?.regionCode;
    const displayAddress = typeof data?.location === 'string' ? data.location.trim() : '';
    const locationData = data?.locationData;

    if (!countryCode || !regionCode || !displayAddress) {
      throw new Error(this.translate.instant('createPlace.selectValidLocation'));
    }

    let newAddress: NewAddressDto | undefined;
    if (locationData && typeof locationData === 'object' && (locationData as any).featureType) {
      newAddress = this.locationSearchService.buildAddressDto(
        locationData,
        countryCode,
        regionCode,
        displayAddress
      );
    } else {
      throw new Error(this.translate.instant('createPlace.selectValidLocation'));
    }

    if (!newAddress) {
      throw new Error(this.translate.instant('createPlace.selectValidLocation'));
    }

    return {
      name: data.name,
      description: data.description,
      category: data.category,
      address: newAddress,
      isCommercial: !!data.isCommercial,
      isMobile: !!data.isMobile,
      isNature: !!data.isNature,
      isResidence: !!data.isResidence,
      isPublicSpace: !!data.isPublicSpace
    };
  }

  public onSuccess = () => {
    this._snackBar.open(this.translate.instant('createPlace.successMessage'), 'Ok');
    this.navigationService.navigate('/feed');
  };

  public onError = () => {
    this._snackBar.open(this.translate.instant('createPlace.errorMessage'), 'Ok');
  };
}
