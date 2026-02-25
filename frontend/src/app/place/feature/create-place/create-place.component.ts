import { Component, inject } from '@angular/core';
import { NewPlaceDto } from '../../data-access/new-place.dto';
import { PlaceService } from '../../data-access/place.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PageConfigModel } from "../../../page/data-access/model/page-config.model";
import { FormConfigModel } from "../../../form/data-access/model/form-config.model";
import { Observable, of } from "rxjs";
import { DynamicPageComponent } from "../../../page/ui/dynamic-page/dynamic-page.component";
import { CategoryService } from "../../../category/data-access/category.service";
import { CountryService } from "../../../country/data-access/country.service";
import { GeocodingService } from "../../../geocoding/data-access/geocoding.service";
import { RegionService } from "../../../region/data-access/region.service";
import { NewAddressDto } from "../../../address/data-access/model/new-address.dto";
import { LocationSearchService } from "../../../address/data-access/location-search.service";
import { LocationResult } from "../../../address/data-access/model/location-result";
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
          hideLabel: true,
          appearance: 'fill',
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
          hideLabel: true,
          iconPrefix: 'description',
          appearance: 'fill',
          rows: 3,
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
          appearance: 'fill',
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
          name: 'country',
          type: 'autocomplete',
          label: this.translate.instant('createPlace.country'),
          iconPrefix: 'flag',
          appearance: 'fill',
          row: 'address-row',
          containerClass: 'field-container',
          dataSource: {
            type: 'remote',
            load: () => this.countryService.list()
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
          appearance: 'fill',
          row: 'address-row',
          disabled: true,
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
          type: 'autocomplete',
          label: this.translate.instant('createPlace.location'),
          iconPrefix: 'place',
          appearance: 'fill',
          dependsOn: ['country', 'region'],
          disabled: true,
          placeholder: this.translate.instant('createPlace.locationPlaceholder'),
          dataSource: {
            type: 'remote-search',
            search: (query: string, dependencies?: { [key: string]: any }) =>
              this.searchUnifiedLocations(query, dependencies)
          },
          trackBy: 'fullAddress',
          displayBy: 'fullAddress',
          hintText: this.translate.instant('createPlace.locationHint')
        },
        {
          name: 'locationPicker',
          type: 'map',
          label: this.translate.instant('createPlace.findOnMap'),
          dependsOn: 'region',
          disabled: true,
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
            fullAddress: 'location',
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

  private searchUnifiedLocations(query: string, dependencies?: { [key: string]: any }): Observable<LocationResult[]> {
    const countryCodeAlpha2 = dependencies?.['country']?.countryCodeAlpha2;
    const regionShortCode = dependencies?.['region']?.regionShortCode;
    return this.locationSearchService.searchUnified(query, countryCodeAlpha2, regionShortCode);
  }

  public saveData = (data: any): Observable<any> => {
    const placeDto: NewPlaceDto = this.transformFormData(data);
    return this.placeService.create(placeDto);
  };

  /**
   * Handles 3 cases for the location field:
   * 1. LocationResult object (from autocomplete) - has isPlace flag
   * 2. GeocodingSuggestionDto object (from map click) - has featureType, no isPlace
   * 3. Plain string (user typed free text without selecting) - manual address
   */
  private transformFormData(data: any): NewPlaceDto {
    const location = data?.location;

    let parentPlaceAliasName: string | undefined;
    let newAddress: NewAddressDto | undefined;

    if (location && typeof location === 'object') {
      if (location.isPlace) {
        parentPlaceAliasName = location.placeAliasName;
      } else if (location.geocodingData) {
        newAddress = this.locationSearchService.buildAddressDto(
          location.geocodingData, data.country?.countryCode, data.region?.regionCode
        );
      } else if (location.featureType) {
        newAddress = this.locationSearchService.buildAddressDto(
          location, data.country?.countryCode, data.region?.regionCode
        );
      }
    } else if (location && typeof location === 'string' && location.trim()) {
      // Case 3: Free text - manual address without coordinates
      newAddress = {
        countryCode: data.country?.countryCode,
        regionCode: data.region?.regionCode,
        formattedAddress: location.trim()
      };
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
      isPublicSpace: !!data.isPublicSpace,
      parentPlaceAliasName: parentPlaceAliasName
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
