import { Component, ElementRef, inject, OnInit, signal, ViewChild } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Observable, tap } from 'rxjs';
import { EditSectionComponent } from '../../../shared/ui/edit-section/edit-section.component';
import { ActivityService } from '../../data-access/activity.service';
import { ActivityResponse, UpdateActivityDto } from '../../data-access/model/activity.model';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { EditAddressSectionComponent } from '../../../address/feature/edit-address-section/edit-address-section.component';
import { OwnerProfileOption, OwnerProfileOptionsService } from '../../../account/data-access/owner-profile-options.service';

@Component({
    selector: 'app-activity-edit',
    imports: [
        EditSectionComponent,
        EditAddressSectionComponent,
        MatProgressSpinnerModule,
        MatButtonModule,
        MatIconModule,
        TranslateModule,
    ],
    templateUrl: './activity-edit.component.html',
    styleUrl: './activity-edit.component.css'
})
export class ActivityEditComponent implements OnInit {
    @ViewChild('photoInput') photoInput!: ElementRef<HTMLInputElement>;

    private activityService = inject(ActivityService);
    private router = inject(Router);
    private route = inject(ActivatedRoute);
    private snackBar = inject(MatSnackBar);
    private translate = inject(TranslateService);
    private navigationService = inject(NavigationService);
    private ownerProfileOptionsService = inject(OwnerProfileOptionsService);

    activity = signal<ActivityResponse | null>(null);
    isLoading = signal(true);
    isUploadingPhoto = false;
    private slug!: string;

    // ── Section: Perfil público ───────────────────────────────────────────────
    personAliasName = signal<string | null>(null);
    availablePlaces = signal<OwnerProfileOption[]>([]);
    availableEvents = signal<OwnerProfileOption[]>([]);
    availableCommunities = signal<OwnerProfileOption[]>([]);
    selectedOwnerAlias = signal<string | null>(null);
    isSavingOwnerAlias = signal(false);

    ngOnInit(): void {
        this.slug = this.route.snapshot.paramMap.get('slug') ?? '';
        this.activityService.getBySlug(this.slug).subscribe({
            next: (a) => {
                this.activity.set(a);
                this.selectedOwnerAlias.set(a.ownerAliasName);
                this.isLoading.set(false);
                this.loadOwnerOptions();
            },
            error: () => {
                this.isLoading.set(false);
                this.router.navigate(['/my-creations']);
            }
        });
    }

    private loadOwnerOptions(): void {
        this.ownerProfileOptionsService.getMyOwnerOptions().subscribe({
            next: (options) => {
                this.personAliasName.set(options.person?.aliasName ?? null);
                this.availablePlaces.set(options.places || []);
                this.availableEvents.set(options.events || []);
                this.availableCommunities.set(options.communities || []);
            },
            error: () => {
                this.personAliasName.set(null);
                this.availablePlaces.set([]);
                this.availableEvents.set([]);
                this.availableCommunities.set([]);
            }
        });
    }

    selectOwnerAlias(aliasName: string): void {
        this.selectedOwnerAlias.set(aliasName);
    }

    saveOwnerAlias(): void {
        const selected = this.selectedOwnerAlias();
        const current = this.activity()?.ownerAliasName;
        if (!selected || selected === current) return;
        const personAlias = this.personAliasName();
        const ownerAliasName = selected === personAlias ? '' : selected;
        this.isSavingOwnerAlias.set(true);
        this.activityService.update(this.slug, { ownerAliasName }).subscribe({
            next: (updated) => {
                this.activity.set(updated);
                this.selectedOwnerAlias.set(updated.ownerAliasName);
                this.isSavingOwnerAlias.set(false);
                this.snackBar.open(this.translate.instant('activity.edit.profileSaveSuccess'), 'Ok', { duration: 3000 });
            },
            error: () => {
                this.isSavingOwnerAlias.set(false);
                this.snackBar.open(this.translate.instant('activity.form.saveEdit'), 'Ok', { duration: 3000 });
            }
        });
    }

    isOwnerAliasDirty(): boolean {
        return this.selectedOwnerAlias() !== this.activity()?.ownerAliasName;
    }

    goBack(): void {
        this.navigationService.back();
    }

    // ── Section: Basic Info ──────────────────────────────────

    get basicInfoFormConfig(): FormConfigModel {
        return {
            fields: [
                {
                    name: 'title',
                    type: 'text',
                    label: this.translate.instant('activity.form.title'),
                    iconPrefix: 'event_repeat',
                    appearance: 'outline',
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
                    validators: [{ type: 'maxLength', value: 1000 }],
                    hintNumber: 1000,
                },
            ]
        };
    }

    get basicInfoData() {
        const a = this.activity();
        return { title: a?.title, description: a?.description };
    }

    saveBasicInfo = (data: any): Observable<any> => {
        const dto: UpdateActivityDto = {
            title: data.title,
            description: data.description || undefined,
        };
        return this.activityService.update(this.slug, dto).pipe(
            tap(updated => this.activity.set(updated))
        );
    };

    // ── Section: Pricing ─────────────────────────────────────

    get pricingFormConfig(): FormConfigModel {
        return {
            fields: [
                {
                    name: 'free',
                    type: 'checkbox',
                    label: this.translate.instant('activity.form.free'),
                },
                {
                    name: 'price',
                    type: 'money',
                    label: this.translate.instant('activity.form.price'),
                    iconPrefix: 'attach_money',
                    appearance: 'outline',
                    priceControlName: 'priceAmount',
                    currencyControlName: 'priceCurrency',
                    currencies: [
                        { value: 'BRL', label: 'R$ - BRL' },
                        { value: 'USD', label: '$ - USD' },
                        { value: 'EUR', label: '€ - EUR' },
                    ],
                    hideWhen: { field: 'free', value: true },
                },
            ]
        };
    }

    get pricingData() {
        const a = this.activity();
        return {
            free: a?.free,
            priceAmount: a?.price ?? null,
            priceCurrency: a?.currency ?? 'BRL'
        };
    }

    savePricing = (data: any): Observable<any> => {
        const dto: UpdateActivityDto = {
            free: !!data.free,
            price: data.free ? undefined : (data.priceAmount != null && String(data.priceAmount).trim() !== ''
                ? Number(data.priceAmount)
                : undefined),
            currency: data.free ? undefined : (data.priceCurrency || 'BRL'),
        };
        return this.activityService.update(this.slug, dto).pipe(
            tap(updated => this.activity.set(updated))
        );
    };

    // ── Section: Details ─────────────────────────────────────

    get detailsFormConfig(): FormConfigModel {
        return {
            fields: [
                {
                    name: 'skillLevel',
                    type: 'toggle-group',
                    label: this.translate.instant('activity.form.skillLevel'),
                    options: [
                        { value: 'ALL', label: this.translate.instant('activity.skillLevel.ALL') },
                        { value: 'BEGINNER', label: this.translate.instant('activity.skillLevel.BEGINNER') },
                        { value: 'INTERMEDIATE', label: this.translate.instant('activity.skillLevel.INTERMEDIATE') },
                        { value: 'ADVANCED', label: this.translate.instant('activity.skillLevel.ADVANCED') },
                    ],
                },
                {
                    name: 'capacity',
                    type: 'text',
                    label: this.translate.instant('activity.form.capacity'),
                    iconPrefix: 'group',
                    appearance: 'outline',
                },
            ]
        };
    }

    get detailsData() {
        const a = this.activity();
        return {
            skillLevel: a?.skillLevel,
            capacity: a?.capacity,
        };
    }

    saveDetails = (data: any): Observable<any> => {
        const dto: UpdateActivityDto = {
            skillLevel: data.skillLevel || undefined,
            capacity: data.capacity ? parseInt(data.capacity, 10) : undefined,
        };
        return this.activityService.update(this.slug, dto).pipe(
            tap(updated => this.activity.set(updated))
        );
    };

    // ── Section: Tags ───────────────────────────────────────

    get tagsFormConfig(): FormConfigModel {
        return {
            fields: [
                {
                    name: 'tags',
                    type: 'chip-list',
                    label: this.translate.instant('activity.form.tags'),
                    appearance: 'outline',
                    maxItems: 5,
                    placeholder: this.translate.instant('activity.form.tagsPlaceholder'),
                },
            ]
        };
    }

    get tagsData() {
        const a = this.activity();
        return { tags: a?.tags ?? [] };
    }

    saveTags = (data: any): Observable<any> => {
        const dto: UpdateActivityDto = {
            tags: Array.isArray(data.tags) ? data.tags.slice(0, 5) : [],
        };
        return this.activityService.update(this.slug, dto).pipe(
            tap(updated => this.activity.set(updated))
        );
    };

    saveAddress = (dto: any): Observable<any> => {
        const updateDto: UpdateActivityDto = dto.placeAliasName
            ? { placeAliasName: dto.placeAliasName }
            : { address: dto.address ?? dto };
        return this.activityService.update(this.slug, updateDto).pipe(
            tap(updated => this.activity.set(updated))
        );
    };

    get currentLocationLabel(): string | null {
        return this.activity()?.address?.displayAddress ?? this.activity()?.addressFormatted ?? null;
    }

    // ── Section: Status ──────────────────────────────────────

    get statusFormConfig(): FormConfigModel {
        return {
            fields: [
                {
                    name: 'status',
                    type: 'toggle-group',
                    label: this.translate.instant('activity.status.ACTIVE'),
                    options: [
                        { value: 'ACTIVE', label: this.translate.instant('activity.status.ACTIVE') },
                        { value: 'PAUSED', label: this.translate.instant('activity.status.PAUSED') },
                        { value: 'CANCELLED', label: this.translate.instant('activity.status.CANCELLED') },
                    ],
                },
            ]
        };
    }

    get statusData() {
        return { status: this.activity()?.status };
    }

    saveStatus = (data: any): Observable<any> => {
        const dto: UpdateActivityDto = { status: data.status };
        return this.activityService.update(this.slug, dto).pipe(
            tap(updated => this.activity.set(updated))
        );
    };

    // ── Photo Upload ─────────────────────────────────────────

    triggerPhotoUpload(): void {
        this.photoInput?.nativeElement.click();
    }

    onPhotoSelected(event: Event): void {
        const input = event.target as HTMLInputElement;
        const file = input.files?.[0];
        if (!file) return;
        this.isUploadingPhoto = true;
        this.activityService.uploadPhoto(this.slug, file).subscribe({
            next: (updated) => {
                this.activity.set(updated);
                this.isUploadingPhoto = false;
            },
            error: () => {
                this.snackBar.open('Error uploading photo', 'Ok');
                this.isUploadingPhoto = false;
            }
        });
    }

    // ── Delete ────────────────────────────────────────────────

    deleteActivity(): void {
        this.activityService.delete(this.slug).subscribe({
            next: () => {
                this.snackBar.open('Activity deleted', 'Ok');
                this.router.navigate(['/my-creations']);
            },
            error: () => this.snackBar.open('Error deleting activity', 'Ok')
        });
    }
}
