import { Component, inject } from '@angular/core';
import { Observable, throwError, of } from 'rxjs';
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
import type { LocationResult } from '../../../address/data-access/model/location-result';

@Component({
    selector: 'app-announcement-create',
    imports: [DynamicPageComponent, TranslateModule],
    templateUrl: './announcement-create.component.html',
    styleUrl: './announcement-create.component.css'
})
export class AnnouncementCreateComponent {

    private countryService = inject(CountryService);
    private regionService = inject(RegionService);
    private locationSearchService = inject(LocationSearchService);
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
                        { value: 'COMMUNITY', label: this.translate.instant('announcement.type.community') },
                    ],
                    validators: [{ type: 'required' }],
                },
                {
                    name: 'description',
                    type: 'textarea',
                    label: this.translate.instant('announcement.form.description'),
                    iconPrefix: 'notes',
                    appearance: 'fill',
                    hideLabel: true,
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
                    name: 'country',
                    type: 'autocomplete',
                    label: this.translate.instant('createPlace.country'),
                    iconPrefix: 'flag',
                    appearance: 'fill',
                    row: 'location-row',
                    dataSource: { type: 'remote', load: () => this.countryService.list() },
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
                    type: 'autocomplete',
                    label: this.translate.instant('announcement.form.location'),
                    iconPrefix: 'place',
                    appearance: 'fill',
                    disabled: true,
                    dependsOn: ['country', 'region'],
                    placeholder: this.translate.instant('announcement.form.locationPlaceholder'),
                    dataSource: {
                        type: 'remote-search',
                        search: (query: string, deps?: { [key: string]: any }) => {
                            const countryCodeAlpha2 = deps?.['country']?.countryCodeAlpha2;
                            const regionShortCode = deps?.['region']?.regionShortCode;
                            return this.locationSearchService.searchUnified(query, countryCodeAlpha2, regionShortCode);
                        },
                    },
                    trackBy: 'fullAddress',
                    displayBy: 'fullAddress',
                },
                {
                    name: 'contactPhone',
                    type: 'text',
                    label: this.translate.instant('announcement.form.contactPhone'),
                    iconPrefix: 'phone',
                    appearance: 'fill',
                    hideLabel: true,
                    validators: [{ type: 'maxLength', value: 50 }],
                    hintNumber: 50,
                },
                {
                    name: 'contactEmail',
                    type: 'text',
                    label: this.translate.instant('announcement.form.contactEmail'),
                    iconPrefix: 'email',
                    appearance: 'fill',
                    hideLabel: true,
                    validators: [{ type: 'maxLength', value: 255 }, { type: 'email' }],
                    hintNumber: 255,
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
        const location: LocationResult | null = data?.location ?? null;
        let placeAliasName: string | undefined;
        let addressDto: any | undefined;

        if (location && typeof location === 'object') {
            if (location.isPlace && location.placeAliasName) {
                placeAliasName = location.placeAliasName;
            } else if (location.geocodingData) {
                addressDto = this.locationSearchService.buildAddressDto(
                    location.geocodingData, data?.country?.countryCode, data?.region?.regionShortCode
                );
            } else if ((location as any).featureType) {
                addressDto = this.locationSearchService.buildAddressDto(
                    location as any, data?.country?.countryCode, data?.region?.regionShortCode
                );
            }
        }

        return {
            title: data.title,
            description: data.description || undefined,
            announcementType: (data.announcementType || 'LOOKING_FOR') as AnnouncementType,
            expiresAt: data.expiresAt || undefined,
            placeAliasName,
            address: addressDto,
            contactPhone: data.contactPhone || undefined,
            contactEmail: data.contactEmail || undefined,
            showAuthor: data.showAuthor ?? true,
            listedOnProfile: data.listedOnProfile ?? true,
            photoUrls: [],
        };
    }
}
