import { Component, inject } from '@angular/core';
import { Observable, catchError, forkJoin, map, of, throwError } from "rxjs";
import { MatSnackBar } from '@angular/material/snack-bar';
import { PageConfigModel } from "../../../page/data-access/model/page-config.model";
import { FormConfigModel } from "../../../form/data-access/model/form-config.model";
import { DynamicPageComponent } from "../../../page/ui/dynamic-page/dynamic-page.component";
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { EventService } from "../../data-access/event.service";
import { NewEventDto } from "../../data-access/model/new-event.dto";
import { EventType } from "../../data-access/model/event-type.enum";
import { CountryService } from "../../../country/data-access/country.service";
import { RegionService } from "../../../region/data-access/region.service";
import { LocationSearchService } from "../../../address/data-access/location-search.service";
import { TranslateService } from "@ngx-translate/core";
import { GeocodingService } from "../../../geocoding/data-access/geocoding.service";
import { PersonService } from "../../../person/data-access/person.service";
import { PlaceService } from "../../../place/data-access/place.service";
import { CommunityApiService } from "../../../community/data-access/community-api.service";

export interface EventTypeOption {
  value: EventType;
  label: string;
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

  private countryService = inject(CountryService);
  private regionService = inject(RegionService);
  private geocodingService = inject(GeocodingService);
  private locationSearchService = inject(LocationSearchService);
  private personService = inject(PersonService);
  private placeService = inject(PlaceService);
  private communityApi = inject(CommunityApiService);
  private translate = inject(TranslateService);

  private getEventTypes(): EventTypeOption[] {
    return [
      { value: EventType.PRESENTIAL, label: this.translate.instant('createEvent.inPerson') },
      { value: EventType.ONLINE, label: this.translate.instant('createEvent.online') },
      { value: EventType.HYBRID, label: this.translate.instant('createEvent.hybrid') }
    ];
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
          name: 'ownerAliasName',
          type: 'select',
          label: this.translate.instant('announcement.form.ownerAlias'),
          iconPrefix: 'alternate_email',
          appearance: 'fill',
          dataSource: {
            type: 'remote',
            load: () => this.loadOwnerAliasOptions()
          },
          trackBy: 'value',
          displayBy: 'label',
        },
        {
          name: 'title',
          type: 'text',
          label: this.translate.instant('createEvent.eventTitle'),
          appearance: 'fill',
          iconPrefix: 'event',
          validators: [
            { type: 'required' },
            { type: 'maxLength', value: 60 }
          ],
          hintNumber: 60,
        },
        {
          name: 'description',
          type: 'textarea',
          label: this.translate.instant('createEvent.description'),
          iconPrefix: 'description',
          appearance: 'fill',
          rows: 2,
          validators: [
            { type: 'maxLength', value: 150 }
          ],
          hintNumber: 150,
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
          name: 'place',
          type: 'autocomplete',
          label: this.translate.instant('locationSelector.placeFieldLabel'),
          iconPrefix: 'store',
          appearance: 'fill',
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
          label: this.translate.instant('createEvent.country'),
          iconPrefix: 'flag',
          appearance: 'fill',
          row: 'location-row',
          containerClass: 'field-container',
          showWhen: { field: 'locationMode', value: 'address' },
          dataSource: {
            type: 'remote',
            load: () => this.countryService.listSupportedForLocation()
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
          label: this.translate.instant('createEvent.eventLocation'),
          iconPrefix: 'place',
          appearance: 'fill',
          showWhen: { field: 'locationMode', value: 'address' },
          placeholder: this.translate.instant('createEvent.locationPlaceholder'),
          validators: [{ type: 'maxLength', value: 150 }],
          hintNumber: 150,
          hintText: this.translate.instant('createEvent.locationPlaceholder')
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

    const locationMode = data?.locationMode === 'place' ? 'place' : 'address';
    if (locationMode === 'place') {
      const selectedPlace = data?.place;
      if (!selectedPlace || typeof selectedPlace !== 'object' || !selectedPlace.isPlace || !selectedPlace.placeAliasName) {
        throw new Error(this.translate.instant('locationSelector.selectValidPlace'));
      }

      return {
        title: data.title,
        description: data.description,
        startDate: start,
        endDate: this.formatToIsoDateTime(data.endDate),
        eventType: eventTypeValue,
        capacity: data.capacity ? parseInt(data.capacity, 10) : undefined,
        externalUrl: data.externalUrl,
        ownerAliasName: data.ownerAliasName || undefined,
        placeAliasName: selectedPlace.placeAliasName
      };
    }

    const countryCode = data?.country?.countryCode;
    const regionCode = data?.region?.regionCode;
    const displayAddress = typeof data?.location === 'string' ? data.location.trim() : '';
    const locationData = data?.locationData;
    if (!countryCode || !regionCode || !displayAddress) {
      throw new Error(this.translate.instant('createEvent.selectValidLocation'));
    }

    let address: any | undefined;
    if (locationData && typeof locationData === 'object' && (locationData as any).featureType) {
      address = this.locationSearchService.buildAddressDto(
        locationData,
        countryCode,
        regionCode,
        displayAddress
      );
    }

    if (!address) {
      throw new Error(this.translate.instant('createEvent.selectValidLocation'));
    }

    return {
      title: data.title,
      description: data.description,
      startDate: start,
      endDate: this.formatToIsoDateTime(data.endDate),
      eventType: eventTypeValue,
      capacity: data.capacity ? parseInt(data.capacity, 10) : undefined,
      externalUrl: data.externalUrl,
      ownerAliasName: data.ownerAliasName || undefined,
      address: address
    };
  }

  private loadOwnerAliasOptions(): Observable<Array<{ value: string; label: string }>> {
    return forkJoin({
      person: this.personService.getCurrentPerson().pipe(catchError(() => of(null))),
      places: this.placeService.getPlacesByPlaceOwner().pipe(catchError(() => of([]))),
      communities: this.communityApi.getMine().pipe(catchError(() => of([]))),
    }).pipe(
      map(({ person, places, communities }) => {
        const options: Array<{ value: string; label: string }> = [];

        if (person?.aliasName) {
          options.push({
            value: person.aliasName,
            label: `&${person.aliasName} · ${this.translate.instant('announcement.edit.profilePerson')}`
          });
        }

        places.forEach((place: any) => {
          options.push({
            value: place.aliasName,
            label: `${place.profile?.name ?? place.aliasName} · ${this.translate.instant('announcement.edit.profilePlace')}`
          });
        });

        communities.forEach((community: any) => {
          options.push({
            value: community.aliasName,
            label: `${community.name ?? community.aliasName} · ${this.translate.instant('announcement.edit.profileCommunity')}`
          });
        });

        return options;
      })
    );
  }

  public onSuccess = () => {
    this._snackBar.open(this.translate.instant('createEvent.successMessage'), 'Ok');
    this.navigationService.navigate('/feed');
  };

  public onError = () => {
    this._snackBar.open(this.translate.instant('createEvent.errorMessage'), 'Ok');
  };
}
