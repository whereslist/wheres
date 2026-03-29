import { Component, inject, OnInit } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute } from '@angular/router';
import { Observable, forkJoin, of, catchError } from 'rxjs';
import { EventService } from '../../../event/data-access/event.service';
import { PersonService } from '../../../person/data-access/person.service';
import { PlaceService } from '../../../place/data-access/place.service';
import { CommunityApiService } from '../../../community/data-access/community-api.service';
import { EventProfileResponse, ScheduleItemResponse } from '../../../event/data-access/model/event-profile-response';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { EditSectionComponent } from '../../../shared/ui/edit-section/edit-section.component';
import { EditPhotoCardComponent } from '../../../shared/ui/edit-photo-card/edit-photo-card.component';
import { EditAddressSectionComponent } from '../../../address/feature/edit-address-section/edit-address-section.component';
import { EditScheduleSectionComponent } from '../../../event/feature/edit-schedule-section/edit-schedule-section.component';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { CommunitySummary } from '../../../community/data-access/model/community.model';

@Component({
  selector: 'app-update-event',
  imports: [
    MatIconModule,
    MatButtonModule,
    EditSectionComponent,
    EditPhotoCardComponent,
    EditAddressSectionComponent,
    EditScheduleSectionComponent,
    TranslateModule
  ],
  templateUrl: './update-event.component.html',
  styleUrl: './update-event.component.css'
})
export class UpdateEventComponent implements OnInit {
  private eventService = inject(EventService);
  private navigationService = inject(NavigationService);
  private snackBar = inject(MatSnackBar);
  private route = inject(ActivatedRoute);
  private translate = inject(TranslateService);
  private personService = inject(PersonService);
  private placeService = inject(PlaceService);
  private communityApi = inject(CommunityApiService);

  event: EventProfileResponse | null = null;
  scheduleData: ScheduleItemResponse[] = [];
  isLoading = true;

  // ── Section: Public profile ───────────────────────────────────────────────
  personAliasName = '';
  availablePlaces: any[] = [];
  availableCommunities: CommunitySummary[] = [];
  selectedOwnerAlias: string | null = null;
  isSavingOwnerAlias = false;

  // === Section configs (declarative) ===

  get basicInfoConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'name', type: 'text',
          label: this.translate.instant('editEvent.name'),
          appearance: 'outline',
          validators: [{ type: 'required' }]
        },
        {
          name: 'aliasName', type: 'text',
          label: this.translate.instant('editEvent.alias'),
          appearance: 'outline',
          textPrefix: '&',
          validators: [{ type: 'required' }],
          hintText: this.translate.instant('editEvent.aliasHint')
        },
        {
          name: 'description', type: 'textarea',
          label: this.translate.instant('editEvent.description'),
          appearance: 'outline', rows: 3
        }
      ]
    };
  }

  get basicInfoData(): any {
    return {
      name: this.event?.profile?.name || '',
      aliasName: this.event?.aliasName || '',
      description: this.event?.profile?.description || ''
    };
  }

  get dateTimeConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'startDate', type: 'datetime-local',
          label: this.translate.instant('editEvent.startDate'),
          appearance: 'outline'
        },
        {
          name: 'endDate', type: 'datetime-local',
          label: this.translate.instant('editEvent.endDate'),
          appearance: 'outline'
        }
      ]
    };
  }

  get dateTimeData(): any {
    return {
      startDate: this.formatDateForInput(this.event?.startDate),
      endDate: this.formatDateForInput(this.event?.endDate)
    };
  }

  get additionalDetailsConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'capacity', type: 'number',
          label: this.translate.instant('editEvent.capacity'),
          appearance: 'outline'
        },
        {
          name: 'externalUrl', type: 'text',
          label: this.translate.instant('editEvent.externalUrl'),
          appearance: 'outline'
        }
      ]
    };
  }

  get additionalDetailsData(): any {
    return {
      capacity: this.event?.capacity || null,
      externalUrl: this.event?.externalUrl || ''
    };
  }

  // === Save callbacks ===

  saveBasicInfo = (data: any): Observable<any> => {
    return this.eventService.updateDetails(this.event!.aliasName, {
      name: data.name, description: data.description, aliasName: data.aliasName
    });
  };

  saveDateTime = (data: any): Observable<any> => {
    return this.eventService.updateDetails(this.event!.aliasName, {
      startDate: data.startDate ? new Date(data.startDate).toISOString() : undefined,
      endDate: data.endDate ? new Date(data.endDate).toISOString() : undefined
    });
  };

  saveAdditionalDetails = (data: any): Observable<any> => {
    return this.eventService.updateDetails(this.event!.aliasName, {
      capacity: data.capacity, externalUrl: data.externalUrl
    });
  };

  saveAddress = (addressDto: any): Observable<any> => {
    return this.eventService.updateAddress(this.event!.aliasName, addressDto);
  };

  saveSchedule = (scheduleItems: any[]): Observable<any> => {
    return this.eventService.updateDetails(this.event!.aliasName, { schedule: scheduleItems });
  };

  get tagsConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'tags',
          type: 'chip-list',
          label: this.translate.instant('editEvent.tags'),
          appearance: 'fill',
          placeholder: this.translate.instant('form.chipPlaceholder'),
        },
      ]
    };
  }

  get tagsData(): any {
    return { tags: this.event?.tags ?? [] };
  }

  saveTags = (data: any): Observable<any> => {
    return this.eventService.updateDetails(this.event!.aliasName, { tags: data.tags ?? [] });
  };

  // === Lifecycle ===

  ngOnInit(): void {
    const aliasName = this.route.snapshot.paramMap.get('aliasName');
    if (aliasName) {
      this.loadEvent(aliasName);
    } else {
      this.isLoading = false;
      this.navigationService.back();
    }
  }

  private loadEvent(aliasName: string): void {
    forkJoin({
      event: this.eventService.findByAliasName(aliasName),
      schedule: this.eventService.getSchedule(aliasName).pipe(catchError(() => of([] as ScheduleItemResponse[])))
    }).subscribe({
      next: ({ event, schedule }) => {
        this.event = event;
        this.selectedOwnerAlias = event.ownerAliasName ?? null;
        this.scheduleData = schedule;
        this.isLoading = false;
        // load available owner options once event is present
        this.loadOwnerOptions();
      },
      error: () => {
        this.isLoading = false;
        this.snackBar.open(this.translate.instant('editEvent.loadError'), this.translate.instant('form.close'), { duration: 3000 });
      }
    });
  }

  private loadOwnerOptions(): void {
    // current person
    this.personService.getCurrentPerson().subscribe({ next: p => this.personAliasName = p.aliasName });
    this.placeService.getPlacesByPlaceOwner().subscribe({ next: pl => this.availablePlaces = pl });
    this.communityApi.getMine().subscribe({ next: communities => this.availableCommunities = communities });
  }

  selectOwnerAlias(aliasName: string): void {
    this.selectedOwnerAlias = aliasName;
  }

  saveOwnerAlias(): void {
    const selected = this.selectedOwnerAlias;
    const current = this.event?.ownerAliasName ?? null;
    if (!selected || selected === current) return;
    const ownerAliasName = selected === this.personAliasName ? '' : selected;
    this.isSavingOwnerAlias = true;
    this.eventService.updateDetails(this.event!.aliasName, { ownerAliasName }).subscribe({
      next: () => {
        // refresh event
        this.eventService.findByAliasName(this.event!.aliasName).subscribe({
          next: e => {
            this.event = e;
            this.selectedOwnerAlias = e.ownerAliasName ?? null;
            this.isSavingOwnerAlias = false;
          }, error: () => this.isSavingOwnerAlias = false
        });
      },
      error: () => { this.isSavingOwnerAlias = false; }
    });
  }

  isOwnerAliasDirty(): boolean {
    return this.selectedOwnerAlias !== (this.event?.ownerAliasName ?? null);
  }

  uploadPhoto(file: File): void {
    this.eventService.uploadPhoto(this.event!.aliasName, file).subscribe({
      next: (response) => {
        if (this.event && response?.profile?.photoUrl) {
          this.event.profile.photoUrl = response.profile.photoUrl;
        }
        this.snackBar.open(this.translate.instant('editEvent.photoSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.snackBar.open(this.translate.instant('editEvent.photoError'), this.translate.instant('form.close'), { duration: 3000 });
      }
    });
  }

  goBack(): void {
    this.navigationService.back();
  }

  private formatDateForInput(dateStr: string | null | undefined): string {
    if (!dateStr) return '';
    return new Date(dateStr).toISOString().slice(0, 16);
  }
}
