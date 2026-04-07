import { Component, inject } from '@angular/core';
import { Observable, of, throwError } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PageConfigModel } from '../../../page/data-access/model/page-config.model';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { DynamicPageComponent } from '../../../page/ui/dynamic-page/dynamic-page.component';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { ActivityService } from '../../data-access/activity.service';
import { CreateActivityDto, ActivitySchedule } from '../../data-access/model/activity.model';
import { LocationSearchService } from '../../../address/data-access/location-search.service';
import { CountryService } from '../../../country/data-access/country.service';
import { RegionService } from '../../../region/data-access/region.service';

@Component({
    selector: 'app-activity-create',
    imports: [DynamicPageComponent, TranslateModule],
    templateUrl: './activity-create.component.html',
    styleUrl: './activity-create.component.css'
})
export class ActivityCreateComponent {

    private translate = inject(TranslateService);
    private activityService = inject(ActivityService);
    private navigationService = inject(NavigationService);
    private locationSearchService = inject(LocationSearchService);
    private countryService = inject(CountryService);
    private regionService = inject(RegionService);
    private snackBar = inject(MatSnackBar);

    public get pageConfig(): PageConfigModel {
        return {
            type: 'details',
            title: this.translate.instant('activity.create.title'),
            description: this.translate.instant('activity.create.subtitle'),
        };
    }

    public get formConfig(): FormConfigModel {
        return {
            fields: [
                {
                    name: 'title',
                    type: 'text',
                    label: this.translate.instant('activity.form.title'),
                    iconPrefix: 'event_repeat',
                    appearance: 'outline',
                    hideLabel: true,
                    placeholder: this.translate.instant('activity.form.titlePlaceholder'),
                    validators: [{ type: 'required' }, { type: 'maxLength', value: 120 }],
                    hintNumber: 120,
                },
                {
                    name: 'description',
                    type: 'textarea',
                    label: this.translate.instant('activity.form.description'),
                    iconPrefix: 'notes',
                    appearance: 'outline',
                    rows: 3,
                    placeholder: this.translate.instant('activity.form.descriptionPlaceholder'),
                    validators: [{ type: 'maxLength', value: 1000 }],
                    hintNumber: 1000,
                },
                {
                    name: 'locationMode',
                    type: 'toggle-group',
                    label: this.translate.instant('locationSelector.modeLabel'),
                    defaultValue: 'place',
                    options: [
                        { value: 'place', label: this.translate.instant('locationSelector.modePlace') },
                        { value: 'address', label: this.translate.instant('locationSelector.modeAddress') },
                    ],
                },
                {
                    name: 'place',
                    type: 'autocomplete',
                    label: this.translate.instant('activity.form.place'),
                    iconPrefix: 'store',
                    appearance: 'outline',
                    placeholder: this.translate.instant('activity.form.placePlaceholder'),
                    dataSource: {
                        type: 'remote-search',
                        search: (query: string) => this.locationSearchService.searchRegisteredPlaces(query),
                    },
                    trackBy: 'placeAliasName',
                    displayBy: 'fullAddress',
                    showWhen: { field: 'locationMode', value: 'place' },
                    validators: [{ type: 'required' }],
                },
                {
                    name: 'country',
                    type: 'autocomplete',
                    label: this.translate.instant('createEvent.country'),
                    iconPrefix: 'flag',
                    appearance: 'outline',
                    row: 'location-row',
                    showWhen: { field: 'locationMode', value: 'address' },
                    dataSource: {
                        type: 'remote',
                        load: () => this.countryService.listSupportedForLocation(),
                    },
                    trackBy: 'countryCode',
                    displayBy: 'name',
                },
                {
                    name: 'region',
                    type: 'autocomplete',
                    label: this.translate.instant('createEvent.state'),
                    iconPrefix: 'map',
                    appearance: 'outline',
                    row: 'location-row',
                    showWhen: { field: 'locationMode', value: 'address' },
                    dependsOn: 'country',
                    dataSource: {
                        type: 'remote',
                        load: (dependencies?: { [key: string]: any }) => {
                            const country = dependencies?.['country'];
                            if (!country || !country.countryCode) return of([]);
                            return this.regionService.listByCountry(country.countryCode);
                        },
                    },
                    trackBy: 'regionShortCode',
                    displayBy: 'name',
                },
                {
                    name: 'location',
                    type: 'text',
                    label: this.translate.instant('createEvent.eventLocation'),
                    iconPrefix: 'place',
                    appearance: 'outline',
                    showWhen: { field: 'locationMode', value: 'address' },
                    placeholder: this.translate.instant('createEvent.locationPlaceholder'),
                    validators: [{ type: 'maxLength', value: 150 }],
                    hintNumber: 150,
                },
                // Schedule: day of week (1=Sun..7=Sat, Wheres convention)
                {
                    name: 'dayOfWeek',
                    type: 'toggle-group',
                    label: this.translate.instant('activity.form.dayOfWeek'),
                    defaultValue: '7',
                    options: [
                        { value: '1', label: this.translate.instant('activity.day.short.1') },
                        { value: '2', label: this.translate.instant('activity.day.short.2') },
                        { value: '3', label: this.translate.instant('activity.day.short.3') },
                        { value: '4', label: this.translate.instant('activity.day.short.4') },
                        { value: '5', label: this.translate.instant('activity.day.short.5') },
                        { value: '6', label: this.translate.instant('activity.day.short.6') },
                        { value: '7', label: this.translate.instant('activity.day.short.7') },
                    ],
                    validators: [{ type: 'required' }],
                },
                {
                    name: 'startTime',
                    type: 'text',
                    label: this.translate.instant('activity.form.startTime'),
                    iconPrefix: 'schedule',
                    appearance: 'outline',
                    placeholder: '19:00',
                    row: 'time-row',
                    validators: [{ type: 'required' }],
                },
                {
                    name: 'endTime',
                    type: 'text',
                    label: this.translate.instant('activity.form.endTime'),
                    iconPrefix: 'schedule',
                    appearance: 'outline',
                    placeholder: '21:00',
                    row: 'time-row',
                },
                {
                    name: 'recurrenceType',
                    type: 'toggle-group',
                    label: this.translate.instant('activity.form.recurrence'),
                    defaultValue: 'WEEKLY',
                    options: [
                        { value: 'WEEKLY', label: this.translate.instant('activity.recurrence.natural.WEEKLY') },
                        { value: 'BIWEEKLY', label: this.translate.instant('activity.recurrence.natural.BIWEEKLY') },
                        { value: 'MONTHLY_FIRST', label: this.translate.instant('activity.recurrence.natural.MONTHLY_FIRST') },
                        { value: 'MONTHLY_LAST', label: this.translate.instant('activity.recurrence.natural.MONTHLY_LAST') },
                    ],
                },
                {
                    name: 'free',
                    type: 'checkbox',
                    label: this.translate.instant('activity.form.free'),
                    defaultValue: true,
                },
                {
                    name: 'price',
                    type: 'text',
                    label: this.translate.instant('activity.form.price'),
                    iconPrefix: 'attach_money',
                    appearance: 'outline',
                    row: 'price-row',
                    hideWhen: { field: 'free', value: true },
                },
                {
                    name: 'currency',
                    type: 'text',
                    label: this.translate.instant('activity.form.currency'),
                    iconPrefix: 'payments',
                    appearance: 'outline',
                    defaultValue: 'BRL',
                    row: 'price-row',
                    hideWhen: { field: 'free', value: true },
                },
                {
                    name: 'capacity',
                    type: 'text',
                    label: this.translate.instant('activity.form.capacity'),
                    iconPrefix: 'group',
                    appearance: 'outline',
                    placeholder: this.translate.instant('activity.form.capacityPlaceholder'),
                },
                {
                    name: 'tags',
                    type: 'text',
                    label: this.translate.instant('activity.form.tags'),
                    iconPrefix: 'sell',
                    appearance: 'outline',
                    placeholder: this.translate.instant('activity.form.tagsPlaceholder'),
                },
            ]
        };
    }

    public saveData = (data: any): Observable<any> => {
        try {
            const dto = this.transformFormData(data);
            return this.activityService.create(dto);
        } catch (err) {
            return throwError(() => err);
        }
    };

    public onSuccess = () => {
        this.snackBar.open(this.translate.instant('activity.create.successMessage'), 'Ok');
        this.navigationService.navigate('/feed');
    };

    private transformFormData(data: any): CreateActivityDto {
        const locationMode = data?.locationMode === 'address' ? 'address' : 'place';

        const schedule: ActivitySchedule = {
            dayOfWeek: parseInt(data.dayOfWeek, 10) || 7,
            startTime: data.startTime?.trim() || '19:00',
            endTime: data.endTime?.trim() || null,
            recurrenceType: data.recurrenceType || 'WEEKLY',
        };

        const tagsRaw = data.tags?.trim();
        const tags = tagsRaw
            ? tagsRaw.split(',').map((t: string) => t.trim()).filter((t: string) => t).slice(0, 5)
            : undefined;

        const dto: CreateActivityDto = {
            title: data.title,
            description: data.description || undefined,
            schedules: [schedule],
            free: !!data.free,
            price: data.free ? undefined : (parseFloat(data.price) || undefined),
            currency: data.free ? undefined : (data.currency || 'BRL'),
            capacity: data.capacity ? parseInt(data.capacity, 10) : undefined,
            tags,
        };

        if (locationMode === 'place') {
            const selectedPlace = data?.place;
            if (!selectedPlace || typeof selectedPlace !== 'object' || !selectedPlace.placeAliasName) {
                throw new Error(this.translate.instant('locationSelector.selectValidPlace'));
            }
            dto.placeAliasName = selectedPlace.placeAliasName;
        } else {
            const country = data?.country;
            if (!country || !country.countryCode) {
                throw new Error(this.translate.instant('createEvent.countryRequired'));
            }
            dto.address = {
                countryCode: country.countryCode,
                latitude: country.latitude ?? 0,
                longitude: country.longitude ?? 0,
                formattedAddress: data.location?.trim() || '',
                displayAddress: data.location?.trim() || undefined,
                regionCode: data.region?.regionShortCode || undefined,
            };
        }

        return dto;
    }
}
