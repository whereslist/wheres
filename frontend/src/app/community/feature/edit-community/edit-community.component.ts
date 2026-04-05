import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Observable, tap } from 'rxjs';
import { EditSectionComponent } from '../../../shared/ui/edit-section/edit-section.component';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { CommunityApiService } from '../../data-access/community-api.service';
import { CommunityProfileResponse, UpdateCommunityDto } from '../../data-access/model/community.model';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';

@Component({
  selector: 'app-edit-community',
  imports: [
    EditSectionComponent,
    MatProgressSpinnerModule,
    MatIconModule,
    MatButtonModule,
    TranslateModule,
  ],
  templateUrl: './edit-community.component.html',
  styleUrl: './edit-community.component.css'
})
export class EditCommunityComponent implements OnInit {

  private readonly route = inject(ActivatedRoute);
  private readonly navigationService = inject(NavigationService);
  private readonly communityApi = inject(CommunityApiService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly translate = inject(TranslateService);

  community = signal<CommunityProfileResponse | null>(null);
  isLoading = signal(true);
  private currentAliasName = '';

  ngOnInit(): void {
    this.currentAliasName = this.route.snapshot.paramMap.get('aliasName') ?? '';
    if (!this.currentAliasName) {
      this.navigationService.back();
      return;
    }

    this.communityApi.getByAliasName(this.currentAliasName).subscribe({
      next: (community) => {
        this.community.set(community);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
        this.snackBar.open(this.translate.instant('community.edit.notFound'), 'Ok', { duration: 3000 });
        this.navigationService.back();
      }
    });
  }

  onBack(): void {
    this.navigationService.back();
  }

  // ── Section: Identity ────────────────────────────────────────────────────

  get identityFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'aliasName',
          type: 'text',
          label: this.translate.instant('community.form.alias'),
          appearance: 'outline',
          textPrefix: '&',
          hintText: this.translate.instant('community.form.aliasHint'),
          validators: [
            { type: 'required' },
            { type: 'minLength', value: 3 },
            { type: 'maxLength', value: 30 },
            { type: 'pattern', value: '^[a-zA-Z0-9_\\-.]+$' }
          ],
        },
        {
          name: 'name',
          type: 'text',
          label: this.translate.instant('community.form.name'),
          appearance: 'outline',
          validators: [
            { type: 'required' },
            { type: 'maxLength', value: 60 }
          ],
          hintNumber: 60,
        },
        {
          name: 'description',
          type: 'textarea',
          label: this.translate.instant('community.form.description'),
          appearance: 'outline',
          rows: 3,
          validators: [{ type: 'maxLength', value: 150 }],
          hintNumber: 150,
        },
      ]
    };
  }

  get identityData() {
    const c = this.community();
    if (!c) return undefined;
    return {
      aliasName: c.aliasName,
      name: c.profile.name,
      description: c.profile.description ?? '',
    };
  }

  saveIdentity = (data: any): Observable<any> => {
    const dto: UpdateCommunityDto = {
      aliasName: data.aliasName?.trim(),
      name: data.name?.trim(),
      description: data.description?.trim() || undefined,
    };
    return this.communityApi.update(this.currentAliasName, dto).pipe(
      tap(updated => {
        this.community.set(updated);
        if (updated.aliasName !== this.currentAliasName) {
          this.currentAliasName = updated.aliasName;
        }
      })
    );
  };

  // ── Section: Privacy ─────────────────────────────────────────────────────

  get privacyFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'visibility',
          type: 'toggle-group',
          label: this.translate.instant('community.form.visibility'),
          options: [
            { value: 'PUBLIC', label: this.translate.instant('community.visibility.PUBLIC') },
            { value: 'REQUEST_TO_JOIN', label: this.translate.instant('community.visibility.REQUEST_TO_JOIN') },
            { value: 'PRIVATE', label: this.translate.instant('community.visibility.PRIVATE') },
          ]
        },
      ]
    };
  }

  get privacyData() {
    const c = this.community();
    if (!c) return undefined;
    return { visibility: c.visibility };
  }

  savePrivacy = (data: any): Observable<any> => {
    const dto: UpdateCommunityDto = { visibility: data.visibility };
    return this.communityApi.update(this.currentAliasName, dto).pipe(
      tap(updated => this.community.set(updated))
    );
  };

  // ── Section: About ───────────────────────────────────────────────────────

  get aboutFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'about',
          type: 'textarea',
          label: this.translate.instant('community.form.about'),
          appearance: 'outline',
          rows: 5,
          validators: [{ type: 'maxLength', value: 1000 }],
          hintNumber: 1000,
        },
        {
          name: 'guidelines',
          type: 'textarea',
          label: this.translate.instant('community.form.guidelines'),
          appearance: 'outline',
          rows: 5,
          validators: [{ type: 'maxLength', value: 1000 }],
          hintNumber: 1000,
        },
      ]
    };
  }

  get aboutData() {
    const c = this.community();
    if (!c) return undefined;
    return {
      about: c.about ?? '',
      guidelines: c.guidelines ?? '',
    };
  }

  saveAbout = (data: any): Observable<any> => {
    const dto: UpdateCommunityDto = {
      about: data.about?.trim() || undefined,
      guidelines: data.guidelines?.trim() || undefined,
    };
    return this.communityApi.update(this.currentAliasName, dto).pipe(
      tap(updated => this.community.set(updated))
    );
  };

  // ── Section: Location & Tags ─────────────────────────────────────────────

  get detailsFormConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'locationHint',
          type: 'text',
          label: this.translate.instant('community.form.locationHint'),
          appearance: 'outline',
          iconPrefix: 'place',
          validators: [{ type: 'maxLength', value: 120 }],
          hintNumber: 120,
        },
        {
          name: 'tags',
          type: 'chip-list',
          label: this.translate.instant('community.form.tags'),
          appearance: 'outline',
          maxItems: 5,
          placeholder: this.translate.instant('community.form.tagsPlaceholder'),
        },
      ]
    };
  }

  get detailsData() {
    const c = this.community();
    if (!c) return undefined;
    return {
      locationHint: c.locationHint ?? '',
      tags: c.tags ?? [],
    };
  }

  saveDetails = (data: any): Observable<any> => {
    const dto: UpdateCommunityDto = {
      locationHint: data.locationHint?.trim() || undefined,
      tags: Array.isArray(data.tags) ? data.tags : [],
    };
    return this.communityApi.update(this.currentAliasName, dto).pipe(
      tap(updated => this.community.set(updated))
    );
  };

  // ── Common success ────────────────────────────────────────────────────────

  onSectionSuccess = () => {
    this.snackBar.open(this.translate.instant('community.edit.success'), 'Ok', { duration: 3000 });
  };
}
