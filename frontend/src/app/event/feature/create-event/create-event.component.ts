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

export interface EventTypeOption {
  value: EventType;
  label: string;
}

export const EVENT_TYPES: EventTypeOption[] = [
  { value: EventType.PRESENTIAL, label: 'Presencial' },
  { value: EventType.ONLINE, label: 'Online' },
  { value: EventType.HYBRID, label: 'Híbrido' }
];

/**
 * Unified location result that can be either a Place or a geocoded Address
 */
export interface LocationResult {
  /** Display name: place name + address for places, just address for geocoded */
  displayName: string;
  /** Secondary line for display (address for places, empty for geocoded) */
  displaySecondary: string;
  /** True if this is an existing Place, false if geocoded address */
  isPlace: boolean;
  /** Place alias name (only for places) */
  placeAliasName?: string;
  /** Full geocoding data (only for new addresses) */
  geocodingData?: any;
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

  /** Regex to match datetime-local format (YYYY-MM-DDTHH:mm or YYYY-MM-DDTHH:mm:ss) */
  private static readonly DATE_TIME_LOCAL_REGEX = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2})?$/;
  
  /** Regex to match date-only format (YYYY-MM-DD) */
  private static readonly DATE_ONLY_REGEX = /^\d{4}-\d{2}-\d{2}$/;

  private searchService = inject(SearchService);
  private countryService = inject(CountryService);
  private regionService = inject(RegionService);
  private geocodingService = inject(GeocodingService);

  public readonly pageConfig: PageConfigModel = {
    type: 'stepper',
    title: 'Criar evento',
    description: 'Preencha as informações em etapas para criar um novo evento.',
    steps: [
      {
        stepNumber: 0,
        title: 'Identidade',
        description: 'Título e tipo do evento',
        icon: 'event'
      },
      {
        stepNumber: 1,
        title: 'Localização e Tempo',
        description: 'Onde e quando acontece',
        icon: 'schedule'
      },
      {
        stepNumber: 2,
        title: 'Detalhes',
        description: 'Informações adicionais',
        icon: 'description'
      }
    ]
  };

  public readonly formConfig: FormConfigModel = {
    fields: [
      // Step 0: Identidade
      {
        name: 'title',
        type: 'text',
        label: 'Título do evento',
        appearance: 'fill',
        iconPrefix: 'event',
        step: 0,
        validators: [
          { type: 'required' }
        ],
        hintText: 'Ex: Festa de Aniversário, Reunião do Clube'
      },
      {
        name: 'eventType',
        type: 'select',
        label: 'Tipo de evento',
        iconPrefix: 'category',
        appearance: 'fill',
        step: 0,
        dataSource: {
          type: 'static',
          data: EVENT_TYPES
        },
        trackBy: 'value',
        displayBy: 'label',
        validators: [
          { type: 'required' }
        ],
        hintText: 'Presencial, Online ou Híbrido'
      },
      // Step 1: Localização e Tempo
      {
        name: 'country',
        type: 'autocomplete',
        label: 'País',
        iconPrefix: 'flag',
        appearance: 'fill',
        row: 'location-row',
        containerClass: 'field-container',
        step: 1,
        dataSource: {
          type: 'remote',
          load: () => this.countryService.list()
        },
        trackBy: 'countryCode',
        displayBy: 'name',
        hintText: 'Selecione o país para buscar endereços'
      },
      {
        name: 'region',
        type: 'autocomplete',
        label: 'Estado',
        iconPrefix: 'map',
        appearance: 'fill',
        row: 'location-row',
        disabled: true,
        dependsOn: 'country',
        step: 1,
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
        label: 'Local do evento',
        iconPrefix: 'place',
        appearance: 'fill',
        dependsOn: ['country', 'region'],
        disabled: true,
        placeholder: 'Buscar lugar cadastrado ou digitar endereço...',
        step: 1,
        dataSource: {
          type: 'remote-search',
          search: (query: string, dependencies?: { [key: string]: any }) =>
            this.searchUnifiedLocations(query, dependencies)
        },
        trackBy: 'displayName',
        displayBy: 'displayName',
        hintText: 'Busca lugares cadastrados e endereços'
      },
      {
        name: 'startDate',
        // Use datetime-local so users can enter both date and time manually
        type: 'datetime-local',
        label: 'Data de início',
        iconPrefix: 'schedule',
        appearance: 'fill',
        row: 'date-row',
        containerClass: 'field-container',
        step: 1,
        validators: [
          { type: 'required' }
        ]
      },
      {
        name: 'endDate',
        type: 'datetime-local',
        label: 'Data de término (Opcional)',
        iconPrefix: 'schedule',
        appearance: 'fill',
        row: 'date-row',
        containerClass: 'field-container',
        step: 1
      },
      // Step 2: Detalhes
      {
        name: 'description',
        type: 'textarea',
        label: 'Descrição (Opcional)',
        iconPrefix: 'description',
        appearance: 'fill',
        step: 2,
        rows: 4,
        hintText: 'Descreva o evento com detalhes para os participantes'
      },
      {
        name: 'capacity',
        type: 'text',
        label: 'Capacidade de pessoas (Opcional)',
        iconPrefix: 'group',
        appearance: 'fill',
        step: 2,
        hintText: 'Número máximo de participantes'
      },
      {
        name: 'externalUrl',
        type: 'text',
        label: 'Link externo (Opcional)',
        iconPrefix: 'link',
        appearance: 'fill',
        step: 2,
        hintText: 'Link para mais informações ou inscrição'
      }
    ]
  };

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

    // Search places from Elasticsearch (always)
    const places$ = this.searchService.autoSuggestionSearch(query, 0).pipe(
      map(response => {
        const places = (response.results || []).filter((item: any) => item.type === 'places');
        return places.map((place: any): LocationResult => ({
          displayName: place.addressFormatted
            ? `${place.name} - ${place.addressFormatted}`
            : place.name,
          displaySecondary: place.addressFormatted || '',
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
        'street'
      ).pipe(
        map(addresses => addresses.map((addr: any): LocationResult => ({
          displayName: addr.fullAddress,
          displaySecondary: '',
          isPlace: false,
          geocodingData: addr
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

    // If the control provided a 'datetime-local' string (e.g. '2026-02-01T18:30'),
    // it's already in local date-time format and backend expects a LocalDateTime-like
    // string (no timezone). Accept and normalize it.
    if (typeof value === 'string') {
      // Accept both date-only and datetime-local inputs.
      if (CreateEventComponent.DATE_TIME_LOCAL_REGEX.test(value)) {
        // Ensure seconds present
        return value.length === 16 ? value + ':00' : value;
      } else if (CreateEventComponent.DATE_ONLY_REGEX.test(value)) {
        // Convert date-only to start of day
        return value + 'T00:00:00';
      }
      // Fallback: try parsing to Date and then format as local LocalDateTime string
      const parsed = new Date(value);
      if (isNaN(parsed.getTime())) {
        return undefined;
      }
      return this.toLocalDateTimeString(parsed);
    }

    if (value instanceof Date) {
      return this.toLocalDateTimeString(value);
    }

    return undefined;
  }

  /**
   * Pads a number with leading zeros to ensure it has at least 2 digits.
   */
  private padNumber(n: number): string {
    return n.toString().padStart(2, '0');
  }

  private toLocalDateTimeString(d: Date): string {
    const year = d.getFullYear();
    const month = this.padNumber(d.getMonth() + 1);
    const day = this.padNumber(d.getDate());
    const hours = this.padNumber(d.getHours());
    const minutes = this.padNumber(d.getMinutes());
    const seconds = this.padNumber(d.getSeconds());
    return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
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

    // Extract location data from the unified location field
    const location: LocationResult | undefined = data?.location;

    let placeAliasName: string | undefined;
    let address: any | undefined;

    if (location) {
      if (location.isPlace) {
        // User selected an existing place
        placeAliasName = location.placeAliasName;
      } else if (location.geocodingData) {
        // User selected a geocoded address - build the address DTO
        const geo = location.geocodingData;
        const context = geo.context || {};

        // Get country and region from form dependencies
        const countryCode = data?.country?.countryCode;
        const regionCode = data?.region?.regionShortCode;

        let streetName = '';
        if (geo.featureType === 'street') {
          streetName = geo.name;
        }

        address = {
          latitude: geo.latitude,
          longitude: geo.longitude,
          countryCode: countryCode,
          regionCode: regionCode,
          formattedAddress: geo.fullAddress,
          streetName: streetName,
          postalCode: context.postcode?.name,
          districtName: context.district?.name,
          cityName: context.place?.name,
          localityName: context.locality?.name,
          neighborhoodName: context.neighborhood?.name
        };
      }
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

  public onSuccess = () => {
    this._snackBar.open('Evento criado com sucesso.', 'Ok');
    this.navigationService.navigate('/feed');
  };

  public onError = () => {
    this._snackBar.open('Falha ao criar o evento.', 'Fechar');
  };
}
