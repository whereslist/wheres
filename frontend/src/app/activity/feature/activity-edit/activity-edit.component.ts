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

@Component({
    selector: 'app-activity-edit',
    imports: [
        EditSectionComponent,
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

    activity = signal<ActivityResponse | null>(null);
    isLoading = signal(true);
    isUploadingPhoto = false;
    private slug!: string;

    ngOnInit(): void {
        this.slug = this.route.snapshot.paramMap.get('slug') ?? '';
        this.activityService.getBySlug(this.slug).subscribe({
            next: (a) => {
                this.activity.set(a);
                this.isLoading.set(false);
            },
            error: () => {
                this.isLoading.set(false);
                this.router.navigate(['/my-creations']);
            }
        });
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
                    appearance: 'fill',
                    validators: [{ type: 'required' }, { type: 'maxLength', value: 120 }],
                    hintNumber: 120,
                },
                {
                    name: 'description',
                    type: 'textarea',
                    label: this.translate.instant('activity.form.description'),
                    iconPrefix: 'notes',
                    appearance: 'fill',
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
                    type: 'text',
                    label: this.translate.instant('activity.form.price'),
                    iconPrefix: 'attach_money',
                    appearance: 'fill',
                    hideWhen: { field: 'free', value: true },
                },
                {
                    name: 'currency',
                    type: 'text',
                    label: this.translate.instant('activity.form.currency'),
                    iconPrefix: 'payments',
                    appearance: 'fill',
                    hideWhen: { field: 'free', value: true },
                },
            ]
        };
    }

    get pricingData() {
        const a = this.activity();
        return { free: a?.free, price: a?.price, currency: a?.currency };
    }

    savePricing = (data: any): Observable<any> => {
        const dto: UpdateActivityDto = {
            free: !!data.free,
            price: data.free ? undefined : (parseFloat(data.price) || undefined),
            currency: data.free ? undefined : (data.currency || 'BRL'),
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
                    appearance: 'fill',
                },
                {
                    name: 'tags',
                    type: 'text',
                    label: this.translate.instant('activity.form.tags'),
                    iconPrefix: 'sell',
                    appearance: 'fill',
                },
            ]
        };
    }

    get detailsData() {
        const a = this.activity();
        return {
            skillLevel: a?.skillLevel,
            capacity: a?.capacity,
            tags: a?.tags?.join(', '),
        };
    }

    saveDetails = (data: any): Observable<any> => {
        const tagsRaw = data.tags?.trim();
        const tags = tagsRaw ? tagsRaw.split(',').map((t: string) => t.trim()).filter((t: string) => t) : undefined;
        const dto: UpdateActivityDto = {
            skillLevel: data.skillLevel || undefined,
            capacity: data.capacity ? parseInt(data.capacity, 10) : undefined,
            tags,
        };
        return this.activityService.update(this.slug, dto).pipe(
            tap(updated => this.activity.set(updated))
        );
    };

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
