import { Component, inject } from '@angular/core';
import { Observable, catchError, forkJoin, map, of, throwError } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PageConfigModel } from '../../../page/data-access/model/page-config.model';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { DynamicPageComponent } from '../../../page/ui/dynamic-page/dynamic-page.component';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { AnnouncementService } from '../../data-access/announcement.service';
import { CreateAnnouncementDto, AnnouncementType } from '../../data-access/model/announcement.model';
import { CountryService } from '../../../country/data-access/country.service';
import { RegionService } from '../../../region/data-access/region.service';
import { LocationSearchService } from '../../../address/data-access/location-search.service';
import { GeocodingService } from '../../../geocoding/data-access/geocoding.service';
import { PersonService } from '../../../person/data-access/person.service';
import { PlaceService } from '../../../place/data-access/place.service';
import { EventService } from '../../../event/data-access/event.service';
import { CommunityApiService } from '../../../community/data-access/community-api.service';

@Component({
    selector: 'app-announcement-create',
    imports: [DynamicPageComponent, TranslateModule],
    templateUrl: './announcement-create.component.html',
    styleUrl: './announcement-create.component.css'
})
export class AnnouncementCreateComponent {

    private countryService = inject(CountryService);
    private regionService = inject(RegionService);
    private geocodingService = inject(GeocodingService);
    private locationSearchService = inject(LocationSearchService);
    private personService = inject(PersonService);
    private placeService = inject(PlaceService);
    private eventService = inject(EventService);
    private communityApi = inject(CommunityApiService);
    private translate = inject(TranslateService);
    private announcementService = inject(AnnouncementService);
    private navigationService = inject(NavigationService);
    private snackBar = inject(MatSnackBar);

    public get pageConfig(): PageConfigModel {
        return {
            type: 'details',
            title: this.translate.instant('createAnnouncement.title'),
            description: this.translate.instant('createAnnouncement.subtitle'),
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
                        load: () => this.loadOwnerAliasOptions(),
                    },
                    trackBy: 'value',
                    displayBy: 'label',
                },
                {
                    name: 'title',
                    type: 'text',
                    label: this.translate.instant('announcement.form.title'),
                    iconPrefix: 'label',
                    appearance: 'fill',
                    hideLabel: true,
                    validators: [{ type: 'required' }, { type: 'maxLength', value: 100 }],
                    hintNumber: 100,
                },
                {
                    name: 'announcementType',
                    type: 'toggle-group',
                    label: this.translate.instant('announcement.form.type'),
                    defaultValue: 'LOOKING_FOR',
                    options: [
                        { value: 'LOOKING_FOR', label: this.translate.instant('announcement.type.looking_for') },
                        { value: 'OFFERING', label: this.translate.instant('announcement.type.offering') },
                        { value: 'LOST_AND_FOUND', label: this.translate.instant('announcement.type.lost_and_found') },
                        { value: 'NEIGHBORHOOD', label: this.translate.instant('announcement.type.neighborhood') },
                    ],
                    validators: [{ type: 'required' }],
                },
                {
                    name: 'description',
                    type: 'textarea',
                    label: this.translate.instant('announcement.form.description'),
                    iconPrefix: 'notes',
                    appearance: 'fill',
                    rows: 4,
                    validators: [{ type: 'maxLength', value: 500 }],
                    hintNumber: 500,
                },
                {
                    name: 'expiresAt',
                    type: 'date',
                    label: this.translate.instant('announcement.form.expiresAt'),
                    iconPrefix: 'event',
                    appearance: 'fill',
                    hideLabel: true,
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
                    appearance: 'fill',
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
                    appearance: 'fill',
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
                    appearance: 'fill',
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
                    label: this.translate.instant('announcement.form.location'),
                    iconPrefix: 'place',
                    appearance: 'fill',
                    showWhen: { field: 'locationMode', value: 'address' },
                    placeholder: this.translate.instant('announcement.form.locationPlaceholder'),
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
                    name: 'showAuthor',
                    type: 'checkbox',
                    label: this.translate.instant('announcement.form.showAuthor'),
                    defaultValue: true,
                },
                {
                    name: 'listedOnProfile',
                    type: 'checkbox',
                    label: this.translate.instant('announcement.form.listOnProfile'),
                    defaultValue: true,
                },
            ]
        };
    }

    public saveData = (data: any): Observable<any> => {
        try {
            const dto = this.transformFormData(data);
            return this.announcementService.create(dto);
        } catch (err) {
            return throwError(() => err);
        }
    };

    public onSuccess = () => {
        this.snackBar.open(this.translate.instant('createAnnouncement.successMessage'), 'Ok');
        this.navigationService.navigate('/feed');
    };

    private transformFormData(data: any): CreateAnnouncementDto {
        const locationMode = data?.locationMode === 'place' ? 'place' : 'address';
        if (locationMode === 'place') {
            const selectedPlace = data?.place;
            if (!selectedPlace || typeof selectedPlace !== 'object' || !selectedPlace.isPlace || !selectedPlace.placeAliasName) {
                throw new Error(this.translate.instant('locationSelector.selectValidPlace'));
            }

            return {
                ownerAliasName: data.ownerAliasName || undefined,
                title: data.title,
                description: data.description || undefined,
                announcementType: (data.announcementType || 'LOOKING_FOR') as AnnouncementType,
                expiresAt: data.expiresAt || undefined,
                placeAliasName: selectedPlace.placeAliasName,
                contactInfo: (data.contactPhone || data.contactEmail) ? {
                    phones: data.contactPhone ? [data.contactPhone] : [],
                    emails: data.contactEmail ? [data.contactEmail] : [],
                } : undefined,
                showAuthor: data.showAuthor ?? true,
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
            throw new Error(this.translate.instant('announcement.form.selectValidLocation'));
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
            throw new Error(this.translate.instant('announcement.form.selectValidLocation'));
        }

        return {
            ownerAliasName: data.ownerAliasName || undefined,
            title: data.title,
            description: data.description || undefined,
            announcementType: (data.announcementType || 'LOOKING_FOR') as AnnouncementType,
            expiresAt: data.expiresAt || undefined,
            address: addressDto,
            contactInfo: (data.contactPhone || data.contactEmail) ? {
                phones: data.contactPhone ? [data.contactPhone] : [],
                emails: data.contactEmail ? [data.contactEmail] : [],
            } : undefined,
            showAuthor: data.showAuthor ?? true,
            listedOnProfile: data.listedOnProfile ?? true,
            photoUrls: [],
        };
    }

    private loadOwnerAliasOptions(): Observable<Array<{ value: string; label: string }>> {
        return forkJoin({
            person: this.personService.getCurrentPerson().pipe(catchError(() => of(null))),
            places: this.placeService.getPlacesByPlaceOwner().pipe(catchError(() => of([]))),
            events: this.eventService.getEventsByOwner().pipe(catchError(() => of([]))),
            communities: this.communityApi.getMine().pipe(catchError(() => of([]))),
        }).pipe(
            map(({ person, places, events, communities }) => {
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

                events.forEach((event: any) => {
                    options.push({
                        value: event.aliasName,
                        label: `${event.profile?.name ?? event.aliasName} · ${this.translate.instant('announcement.edit.profileEvent')}`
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
}
