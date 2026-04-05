import { Component, ElementRef, inject, OnInit, signal, ViewChild } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Observable, tap } from 'rxjs';
import { CdkDragDrop, DragDropModule, moveItemInArray } from '@angular/cdk/drag-drop';
import { EditSectionComponent } from '../../../shared/ui/edit-section/edit-section.component';
import { EditAddressSectionComponent } from '../../../address/feature/edit-address-section/edit-address-section.component';
import { AnnouncementService } from '../../data-access/announcement.service';
import { AnnouncementResponse, UpdateAnnouncementDto } from '../../data-access/model/announcement.model';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { PersonService } from '../../../person/data-access/person.service';
import { PlaceService } from '../../../place/data-access/place.service';
import { EventService } from '../../../event/data-access/event.service';
import { CommunityApiService } from '../../../community/data-access/community-api.service';
import { PlaceResponse } from '../../../place/data-access/place-response';
import { EventProfileResponse } from '../../../event/data-access/model/event-profile-response';
import { CommunitySummary } from '../../../community/data-access/model/community.model';
import { Title } from '@angular/platform-browser';
import { NavigationService } from '../../../shared/data-access/navigation.service';

@Component({
    selector: 'app-announcement-edit',
    imports: [
        EditSectionComponent,
        EditAddressSectionComponent,
        MatProgressSpinnerModule,
        MatButtonModule,
        MatIconModule,
        TranslateModule,
        DragDropModule
    ],
    templateUrl: './announcement-edit.component.html',
    styleUrl: './announcement-edit.component.css'
})
export class AnnouncementEditComponent implements OnInit {
    @ViewChild('photoInput') photoInput!: ElementRef<HTMLInputElement>;

    private announcementService = inject(AnnouncementService);
    private personService = inject(PersonService);
    private placeService = inject(PlaceService);
    private eventService = inject(EventService);
    private communityApi = inject(CommunityApiService);
    private router = inject(Router);
    private route = inject(ActivatedRoute);
    private snackBar = inject(MatSnackBar);
    private translate = inject(TranslateService);
    private navigationService = inject(NavigationService);
    private titleService = inject(Title);

    announcement = signal<AnnouncementResponse | null>(null);
    isLoading = signal(true);
    isUploadingPhoto = false;
    private slug!: string;

    // ── Section: Public profile ───────────────────────────────────────────────
    personAliasName = signal<string | null>(null);
    availablePlaces = signal<PlaceResponse[]>([]);
    availableEvents = signal<EventProfileResponse[]>([]);
    availableCommunities = signal<CommunitySummary[]>([]);
    selectedOwnerAlias = signal<string | null>(null);
    isSavingOwnerAlias = signal(false);

    ngOnInit(): void {
        this.slug = this.route.snapshot.paramMap.get('slug') ?? '';
        this.announcementService.getBySlug(this.slug).subscribe({
            next: (a) => {
                this.announcement.set(a);
                this.titleService.setTitle(`${a?.title} ~ Wheres`);
                this.selectedOwnerAlias.set(a.ownerAliasName);
                this.isLoading.set(false);
                this.loadOwnerOptions();
            },
            error: () => {
                this.isLoading.set(false);
                this.snackBar.open(this.translate.instant('announcement.notFound'), 'Ok', { duration: 3000 });
                this.router.navigate(['/feed']);
            }
        });
    }

    private loadOwnerOptions(): void {
        this.personService.getCurrentPerson().subscribe({
            next: (person) => this.personAliasName.set(person.aliasName)
        });
        this.placeService.getPlacesByPlaceOwner().subscribe({
            next: (places) => this.availablePlaces.set(places)
        });
        this.eventService.getEventsByOwner().subscribe({
            next: (events) => this.availableEvents.set(events)
        });
        this.communityApi.getMine().subscribe({
            next: (communities) => this.availableCommunities.set(communities)
        });
    }

    selectOwnerAlias(aliasName: string): void {
        this.selectedOwnerAlias.set(aliasName);
    }

    saveOwnerAlias(): void {
        const selected = this.selectedOwnerAlias();
        const current = this.announcement()?.ownerAliasName;
        if (!selected || selected === current) return;
        const personAlias = this.personAliasName();
        const ownerAliasName = selected === personAlias ? '' : selected;
        this.isSavingOwnerAlias.set(true);
        this.announcementService.update(this.slug, { ownerAliasName }).subscribe({
            next: (updated) => {
                this.announcement.set(updated);
                this.selectedOwnerAlias.set(updated.ownerAliasName);
                this.isSavingOwnerAlias.set(false);
                this.snackBar.open(this.translate.instant('announcement.edit.profileSaveSuccess'), 'Ok', { duration: 3000 });
            },
            error: () => {
                this.isSavingOwnerAlias.set(false);
                this.snackBar.open(this.translate.instant('announcement.edit.saveError'), 'Ok', { duration: 3000 });
            }
        });
    }

    isOwnerAliasDirty(): boolean {
        return this.selectedOwnerAlias() !== this.announcement()?.ownerAliasName;
    }

    onBack(): void {
        this.navigationService.back();
    }

    // ── Section: Type ─────────────────────────────────────────────────────────

    get typeFormConfig(): FormConfigModel {
        return {
            fields: [
                {
                    name: 'announcementType',
                    type: 'toggle-group',
                    label: this.translate.instant('announcement.form.type'),
                    options: [
                        { value: 'LOOKING_FOR', label: this.translate.instant('announcement.type.looking_for') },
                        { value: 'OFFERING', label: this.translate.instant('announcement.type.offering') },
                        { value: 'LOST_AND_FOUND', label: this.translate.instant('announcement.type.lost_and_found') },
                        { value: 'NEIGHBORHOOD', label: this.translate.instant('announcement.type.neighborhood') },
                    ],
                    validators: [{ type: 'required' }],
                },
                {
                    name: 'expiresAt',
                    type: 'date',
                    label: this.translate.instant('announcement.form.expiresAt'),
                    iconPrefix: 'event',
                    appearance: 'outline',
                    hideLabel: true,
                },
            ]
        };
    }

    get typeData() {
        const a = this.announcement();
        if (!a) return undefined;
        return {
            announcementType: a.announcementType ?? 'LOOKING_FOR',
            expiresAt: a.expiresAt ?? null,
        };
    }

    saveType = (data: any): Observable<any> => {
        const dto: UpdateAnnouncementDto = {
            announcementType: data.announcementType,
            expiresAt: data.expiresAt || undefined,
        };
        return this.announcementService.update(this.slug, dto).pipe(
            tap(updated => this.announcement.set(updated))
        );
    };

    // ── Section: Basic info ───────────────────────────────────────────────────

    get basicInfoFormConfig(): FormConfigModel {
        return {
            fields: [
                {
                    name: 'title',
                    type: 'text',
                    label: this.translate.instant('announcement.form.title'),
                    appearance: 'outline',
                    validators: [{ type: 'required' }, { type: 'maxLength', value: 100 }],
                    hintNumber: 100,
                },
                {
                    name: 'description',
                    type: 'textarea',
                    label: this.translate.instant('announcement.form.description'),
                    appearance: 'outline',
                    rows: 4,
                    validators: [{ type: 'maxLength', value: 500 }],
                    hintNumber: 500,
                },
            ]
        };
    }

    get basicInfoData() {
        const a = this.announcement();
        if (!a) return undefined;
        return { title: a.title, description: a.description ?? '' };
    }

    saveBasicInfo = (data: any): Observable<any> => {
        const dto: UpdateAnnouncementDto = {
            title: data.title,
            description: data.description || undefined,
        };
        return this.announcementService.update(this.slug, dto).pipe(
            tap(updated => this.announcement.set(updated))
        );
    };

    // ── Section: Contact ──────────────────────────────────────────────────────

    get contactFormConfig(): FormConfigModel {
        return {
            fields: [
                {
                    name: 'phones',
                    type: 'chip-list',
                    label: this.translate.instant('announcement.form.contactPhone'),
                    iconPrefix: 'phone',
                    appearance: 'outline',
                    placeholder: this.translate.instant('form.chipPlaceholder'),
                },
                {
                    name: 'emails',
                    type: 'chip-list',
                    label: this.translate.instant('announcement.form.contactEmail'),
                    iconPrefix: 'email',
                    appearance: 'outline',
                    placeholder: this.translate.instant('form.chipPlaceholder'),
                },
            ]
        };
    }

    get contactData() {
        const a = this.announcement();
        if (!a) return undefined;
        return { phones: a.contactInfo?.phones ?? [], emails: a.contactInfo?.emails ?? [] };
    }

    saveContact = (data: any): Observable<any> => {
        const dto: UpdateAnnouncementDto = {
            contactInfo: { phones: data.phones ?? [], emails: data.emails ?? [] },
        };
        return this.announcementService.update(this.slug, dto).pipe(
            tap(updated => this.announcement.set(updated))
        );
    };

    // ── Section: Visibility ───────────────────────────────────────────────────

    get visibilityFormConfig(): FormConfigModel {
        return {
            fields: [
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

    get visibilityData() {
        const a = this.announcement();
        if (!a) return undefined;
        return { showAuthor: a.showAuthor, listedOnProfile: a.listedOnProfile };
    }

    saveVisibility = (data: any): Observable<any> => {
        const dto: UpdateAnnouncementDto = {
            showAuthor: data.showAuthor,
            listedOnProfile: data.listedOnProfile,
        };
        return this.announcementService.update(this.slug, dto).pipe(
            tap(updated => this.announcement.set(updated))
        );
    };

    // ── Common success ─────────────────────────────────────────────────────────

    onSectionSuccess = () => {
        this.snackBar.open(this.translate.instant('announcement.edit.saveSuccess'), 'Ok', { duration: 3000 });
    };

    // ── Photos ────────────────────────────────────────────────────────────────

    triggerPhotoUpload(): void {
        this.photoInput?.nativeElement.click();
    }

    onPhotoSelected(event: Event): void {
        const input = event.target as HTMLInputElement;
        if (!input.files?.[0]) return;
        const file = input.files[0];
        input.value = '';
        this.isUploadingPhoto = true;
        this.announcementService.uploadPhoto(this.slug, file).subscribe({
            next: (updated) => {
                this.announcement.set(updated);
                this.isUploadingPhoto = false;
                this.snackBar.open(this.translate.instant('announcement.edit.photoSuccess'), 'Ok', { duration: 3000 });
            },
            error: () => {
                this.isUploadingPhoto = false;
                this.snackBar.open(this.translate.instant('announcement.edit.photoError'), 'Ok', { duration: 3000 });
            }
        });
    }

    onPhotoDrop(event: CdkDragDrop<string[]>): void {
        if (event.previousIndex === event.currentIndex) return;
        const count = this.announcement()!.photoUrls.length;
        const order = Array.from({ length: count }, (_, i) => i);
        moveItemInArray(order, event.previousIndex, event.currentIndex);
        this.announcementService.reorderPhotos(this.slug, order).subscribe({
            next: (updated) => this.announcement.set(updated),
            error: () => this.snackBar.open(this.translate.instant('announcement.edit.photoError'), 'Ok', { duration: 3000 })
        });
    }

    removePhoto(index: number): void {
        this.announcementService.removePhotoByIndex(this.slug, index).subscribe({
            next: (updated) => {
                this.announcement.set(updated);
                this.snackBar.open(this.translate.instant('announcement.edit.photoRemoved'), 'Ok', { duration: 3000 });
            },
            error: () => {
                this.snackBar.open(this.translate.instant('announcement.edit.photoError'), 'Ok', { duration: 3000 });
            }
        });
    }

    // ── Location ──────────────────────────────────────────────────────────────

    saveAddress = (dto: any): Observable<any> => {
        const updateDto: UpdateAnnouncementDto = dto.placeAliasName
            ? { placeAliasName: dto.placeAliasName }
            : { address: dto.address ?? dto };
        return this.announcementService.update(this.slug, updateDto).pipe(
            tap((updated) => this.announcement.set(updated))
        );
    };

    get currentLocationLabel(): string | null {
        return this.announcement()?.address?.displayAddress ?? this.announcement()?.addressFormatted ?? null;
    }
}
