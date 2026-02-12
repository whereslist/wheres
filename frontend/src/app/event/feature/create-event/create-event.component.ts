import { Component, inject } from '@angular/core';
import { Observable, throwError, map, forkJoin, of, catchError } from "rxjs";
import { MatSnackBar } from '@angular/material/snack-bar';
import { PageConfigModel } from "../../../page/data-access/model/page-config.model";
import { FormConfigModel } from "../../../form/data-access/model/form-config.model";
import { DynamicPageComponent } from "../../../page/ui/dynamic-page/dynamic-page.component";
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { EventService } from "../../data-access/event.service";
import { NewEventDto } from "../../data-access/model/new-event.dto";
import { EventType } from "../../data-access/model/event-type.enum";
import { SearchService } from "../../../search/data-access/search.service";
import { CountryService } from "../../../country/data-access/country.service";
import { RegionService } from "../../../region/data-access/region.service";
import { GeocodingService } from "../../../geocoding/data-access/geocoding.service";
import { LocalStorageService } from "../../../shared/data-access/local-storage.service";
import { TranslateService } from "@ngx-translate/core";

export interface EventTypeOption {
  value: EventType;
  label: string;
}

// EVENT_TYPES is now a method to support translation

/**
 * Unified location result: Place, geocoded Address, or free text.
 * Uses `fullAddress` as display property for compatibility with GeocodingSuggestionDto.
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
  selector: 'app-create-event',
  imports: [
    DynamicPageComponent
  ],
  templateUrl: './create-event.component.html',
  styleUrl: './create-event.component.css'
})
export class CreateEventComponent {

  private searchService = inject(SearchService);
  private countryService = inject(CountryService);
  private regionService = inject(RegionService);
  private geocodingService = inject(GeocodingService);
  private localStorageService = inject(LocalStorageService);
  private translate = inject(TranslateService);

  private getEventTypes(): EventTypeOption[] {
    return [
      { value: EventType.PRESENTIAL, label: this.translate.instant('createEvent.inPerson') },
      { value: EventType.ONLINE, label: this.translate.instant('createEvent.online') },
      { value: EventType.HYBRID, label: this.translate.instant('createEvent.hybrid') }
    ];
  }

  private getMapboxLanguage(): string | undefined {
    const wsLang = this.localStorageService.getItem('ws_lang');
    if (!wsLang) return undefined;
    return wsLang.split('-')[0];
  }

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('createEvent.title'),
      description: this.translate.instant('createEvent.subtitle'),
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'title',
          type: 'text',
          label: this.translate.instant('createEvent.eventTitle'),
          hideLabel: true,
          appearance: 'fill',
          iconPrefix: 'event',
          validators: [
            { type: 'required' }
          ],
        },
        {
          name: 'description',
          type: 'textarea',
          label: this.translate.instant('createEvent.description'),
          hideLabel: true,
          iconPrefix: 'description',
          appearance: 'fill',
          rows: 3
        },
        {
          name: 'eventType',
          type: 'select',
          label: this.translate.instant('createEvent.eventType'),
          iconPrefix: 'category',
          appearance: 'fill',
          dataSource: {
            type: 'static',
            data: this.getEventTypes()
          },
          trackBy: 'value',
          displayBy: 'label',
          validators: [
            { type: 'required' }
          ]
        },
        {
          name: 'country',
          type: 'autocomplete',
          label: this.translate.instant('createEvent.country'),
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
          hintText: this.translate.instant('createEvent.locationPlaceholder')
        },
        {
          name: 'region',
          type: 'autocomplete',
          label: this.translate.instant('createEvent.state'),
          iconPrefix: 'map',
          appearance: 'fill',
          row: 'location-row',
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
          label: this.translate.instant('createEvent.eventLocation'),
          iconPrefix: 'place',
          appearance: 'fill',
          dependsOn: ['country', 'region'],
          disabled: true,
          placeholder: this.translate.instant('createEvent.locationPlaceholder'),
          dataSource: {
            type: 'remote-search',
            search: (query: string, dependencies?: { [key: string]: any }) =>
              this.searchUnifiedLocations(query, dependencies)
          },
          trackBy: 'fullAddress',
          displayBy: 'fullAddress',
          hintText: this.translate.instant('createEvent.locationPlaceholder')
        },
        {
          name: 'startDate',
          type: 'datetime-local',
          label: this.translate.instant('createEvent.startDate'),
          iconPrefix: 'schedule',
          appearance: 'fill',
          validators: [
            { type: 'required' }
          ]
        },
        {
          name: 'endDate',
          type: 'datetime-local',
          label: this.translate.instant('createEvent.endDate'),
          iconPrefix: 'schedule',
          appearance: 'fill'
        }
      ]
    };
  }

  private eventService = inject(EventService);
  private navigationService = inject(NavigationService);
  private _snackBar = inject(MatSnackBar);

  /**
   * Unified search that combines:
   * 1. Places from Elasticsearch (existing registered places)
   * 2. Addresses from Geocoding API (new addresses)
   * 
   * For Places: shows "Place Name - Address"
   * For Geocoded addresses: shows just the address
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
    try {
      const eventDto: NewEventDto = this.transformFormData(data);
      return this.eventService.create(eventDto);
    } catch (err) {
      return throwError(() => err);
    }
  };

  private formatToIsoDateTime(value: any): string | undefined {
    if (!value) {
      return undefined;
    }

    const date = value instanceof Date ? value : new Date(value);
    if (isNaN(date.getTime())) {
      return undefined;
    }

    return date.toISOString();
  }

  private transformFormData(data: any): NewEventDto {
    const start = this.formatToIsoDateTime(data.startDate);
    if (!start) {
      throw new Error('Data de início inválida ou ausente');
    }

    const eventTypeValue = data?.eventType?.value ?? data?.eventType;
    if (!eventTypeValue) {
      throw new Error('Tipo de evento inválido ou ausente');
    }

    const location = data?.location;

    let placeAliasName: string | undefined;
    let address: any | undefined;

    if (location && typeof location === 'object') {
      if (location.isPlace) {
        // User selected an existing place from autocomplete
        placeAliasName = location.placeAliasName;
      } else if (location.geocodingData) {
        // User selected a geocoded address from autocomplete
        address = this.buildAddressFromGeocoding(location.geocodingData, data);
      } else if (location.featureType) {
        // GeocodingSuggestionDto (e.g. from map click)
        address = this.buildAddressFromGeocoding(location, data);
      }
    } else if (location && typeof location === 'string' && location.trim()) {
      // Free text - manual address without coordinates
      address = {
        countryCode: data?.country?.countryCode,
        regionCode: data?.region?.regionCode,
        formattedAddress: location.trim()
      };
    }

    return {
      title: data.title,
      description: data.description,
      startDate: start,
      endDate: this.formatToIsoDateTime(data.endDate),
      eventType: eventTypeValue,
      capacity: data.capacity ? parseInt(data.capacity, 10) : undefined,
      externalUrl: data.externalUrl,
      placeAliasName: placeAliasName,
      address: address
    };
  }

  private buildAddressFromGeocoding(geo: any, data: any): any {
    const context = geo.context || {};

    let streetName = '';
    if (geo.featureType === 'street') {
      streetName = geo.name;
    }

    return {
      latitude: geo.latitude,
      longitude: geo.longitude,
      countryCode: data?.country?.countryCode,
      regionCode: data?.region?.regionCode,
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
    this._snackBar.open(this.translate.instant('createEvent.successMessage'), 'Ok');
    this.navigationService.navigate('/feed');
  };

  public onError = () => {
    this._snackBar.open(this.translate.instant('createEvent.errorMessage'), 'Ok');
  };
}
