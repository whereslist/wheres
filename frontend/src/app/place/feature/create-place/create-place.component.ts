import { Component, inject } from '@angular/core';
import { NewPlaceDto } from '../../data-access/new-place.dto';
import { PlaceService } from '../../data-access/place.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PageConfigModel } from "../../../page/data-access/model/page-config.model";
import { FormConfigModel } from "../../../form/data-access/model/form-config.model";
import { Observable, of, forkJoin, map, catchError } from "rxjs";
import { DynamicPageComponent } from "../../../page/ui/dynamic-page/dynamic-page.component";
import { CategoryService } from "../../../category/data-access/category.service";
import { CountryService } from "../../../country/data-access/country.service";
import { GeocodingService } from "../../../geocoding/data-access/geocoding.service";
import { RegionService } from "../../../region/data-access/region.service";
import { NewAddressDto } from "../../../address/data-access/model/new-address.dto";
import { SearchService } from "../../../search/data-access/search.service";
import { LocalStorageService } from "../../../shared/data-access/local-storage.service";
import { TranslateService } from "@ngx-translate/core";

/**
 * Unified location result: Place (parent), geocoded Address, or map click.
 * Uses `fullAddress` as display property for compatibility with both
 * autocomplete (LocationResult) and map picker (GeocodingSuggestionDto).
 */
export interface LocationResult {
  fullAddress: string;
  displaySecondary: string;
  isPlace: boolean;
  placeAliasName?: string;
  geocodingData?: any;
  latitude?: number;
  longitude?: number;
}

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
            { type: 'required' }
          ],
        },
        {
          name: 'description',
          type: 'text',
          label: this.translate.instant('createPlace.description'),
          hideLabel: true,
          iconPrefix: 'description',
          appearance: 'fill'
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
                this.getMapboxLanguage()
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
  private searchService = inject(SearchService);
  private localStorageService = inject(LocalStorageService);
  private navigationService = inject(NavigationService);
  private _snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);

  private getMapboxLanguage(): string | undefined {
    const wsLang = this.localStorageService.getItem('ws_lang');
    if (!wsLang) return undefined;
    return wsLang.split('-')[0];
  }

  /**
   * Unified search that combines:
   * 1. Places from Elasticsearch (existing registered places - will be used as parent)
   * 2. Addresses from Geocoding API (new addresses)
   */
  private searchUnifiedLocations(query: string, dependencies?: { [key: string]: any }): Observable<LocationResult[]> {
    if (!query || query.trim().length < 2) {
      return of([]);
    }

    const countryCodeAlpha2 = dependencies?.['country']?.countryCodeAlpha2;
    const regionShortCode = dependencies?.['region']?.regionShortCode;

    // Search places from Elasticsearch (only places)
    const places$ = this.searchService.searchPlaces(query, 0).pipe(
      map(response => {
        return (response.results || []).map((place: any): LocationResult => ({
          fullAddress: place.address
            ? `${place.name} - ${place.address}`
            : place.name,
          displaySecondary: place.address || '',
          isPlace: true,
          placeAliasName: place.aliasName
        }));
      }),
      catchError(() => of([]))
    );

    // Search addresses from Geocoding API (only if country and region are selected)
    let geocoding$: Observable<LocationResult[]> = of([]);
    if (countryCodeAlpha2 && regionShortCode) {
      geocoding$ = this.geocodingService.forwardGeocoding(
        query,
        countryCodeAlpha2.toLowerCase(),
        regionShortCode.toLowerCase(),
        'street',
        this.getMapboxLanguage()
      ).pipe(
        map(addresses => addresses.map((addr: any): LocationResult => ({
          fullAddress: addr.fullAddress,
          displaySecondary: '',
          isPlace: false,
          geocodingData: addr,
          latitude: addr.latitude,
          longitude: addr.longitude
        }))),
        catchError(() => of([]))
      );
    }

    // Combine both results: places first, then geocoded addresses
    return forkJoin([places$, geocoding$]).pipe(
      map(([places, addresses]) => [...places, ...addresses])
    );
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
        // Case 1a: User selected an existing place from autocomplete
        parentPlaceAliasName = location.placeAliasName;
      } else if (location.geocodingData) {
        // Case 1b: User selected a geocoded address from autocomplete
        newAddress = this.buildAddressFromGeocoding(location.geocodingData, data);
      } else if (location.featureType) {
        // Case 2: GeocodingSuggestionDto from map click (no isPlace, has featureType)
        newAddress = this.buildAddressFromGeocoding(location, data);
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

  private buildAddressFromGeocoding(geo: any, data: any): NewAddressDto {
    const context = geo.context || {};

    let streetName = '';
    if (geo.featureType === 'street') {
      streetName = geo.name;
    }

    return {
      latitude: geo.latitude,
      longitude: geo.longitude,
      countryCode: data.country?.countryCode,
      regionCode: data.region?.regionCode,
      formattedAddress: geo.fullAddress,
      streetName: streetName,
      postalCode: context.postcode?.name,
      districtName: context.district?.name,
      cityName: context.place?.name,
      localityName: context.locality?.name,
      neighborhoodName: context.neighborhood?.name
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
