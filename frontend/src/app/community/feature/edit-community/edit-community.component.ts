import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { PageConfigModel } from '../../../page/data-access/model/page-config.model';
import { DynamicPageComponent } from '../../../page/ui/dynamic-page/dynamic-page.component';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { CommunityApiService } from '../../data-access/community-api.service';
import { CommunityProfileResponse, UpdateCommunityDto } from '../../data-access/model/community.model';

@Component({
  selector: 'app-edit-community',
  imports: [DynamicPageComponent, TranslateModule],
  templateUrl: './edit-community.component.html',
  styleUrl: './edit-community.component.css'
})
export class EditCommunityComponent implements OnInit {

  private readonly route = inject(ActivatedRoute);
  private readonly navigationService = inject(NavigationService);
  private readonly communityApi = inject(CommunityApiService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly translate = inject(TranslateService);

  currentAliasName = '';
  isLoading = signal(true);
  initialData = signal<any | null>(null);

  ngOnInit(): void {
    this.currentAliasName = this.route.snapshot.paramMap.get('aliasName') ?? '';
    if (!this.currentAliasName) {
      this.navigationService.back();
      return;
    }

    this.communityApi.getByAliasName(this.currentAliasName).subscribe({
      next: (community) => {
        this.initialData.set(this.toFormData(community));
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
        this.navigationService.back();
      }
    });
  }

  get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('community.edit.title'),
      description: this.translate.instant('community.edit.subtitle'),
    };
  }

  get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'aliasName',
          type: 'text',
          label: this.translate.instant('community.form.alias'),
          appearance: 'fill',
          textPrefix: '&',
          validators: [
            { type: 'required' },
            { type: 'minLength', value: 3 },
            { type: 'maxLength', value: 30 },
            { type: 'pattern', value: '^[\\\\p{L}\\\\p{N}_\\\\-.]+$' }
          ],
        },
        {
          name: 'name',
          type: 'text',
          label: this.translate.instant('community.form.name'),
          appearance: 'fill',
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
          appearance: 'fill',
          rows: 3,
          validators: [{ type: 'maxLength', value: 150 }],
          hintNumber: 150,
        },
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
        {
          name: 'locationHint',
          type: 'text',
          label: this.translate.instant('community.form.locationHint'),
          appearance: 'fill',
          validators: [{ type: 'maxLength', value: 120 }],
          hintNumber: 120,
        },
        {
          name: 'about',
          type: 'textarea',
          label: this.translate.instant('community.form.about'),
          appearance: 'fill',
          rows: 5,
          validators: [{ type: 'maxLength', value: 1000 }],
          hintNumber: 1000,
        },
        {
          name: 'guidelines',
          type: 'textarea',
          label: this.translate.instant('community.form.guidelines'),
          appearance: 'fill',
          rows: 5,
          validators: [{ type: 'maxLength', value: 1000 }],
          hintNumber: 1000,
        },
        {
          name: 'tags',
          type: 'chip-list',
          label: this.translate.instant('community.form.tags'),
          appearance: 'fill',
          placeholder: this.translate.instant('community.form.tagsPlaceholder'),
        }
      ]
    };
  }

  saveData = (data: any): Observable<any> => {
    const dto: UpdateCommunityDto = {
      aliasName: data.aliasName?.trim(),
      name: data.name?.trim(),
      description: data.description?.trim() || undefined,
      about: data.about?.trim() || undefined,
      guidelines: data.guidelines?.trim() || undefined,
      locationHint: data.locationHint?.trim() || undefined,
      visibility: data.visibility ?? 'PUBLIC',
      tags: Array.isArray(data.tags) ? data.tags : []
    };

    return this.communityApi.update(this.currentAliasName, dto).pipe(
      tap((response: CommunityProfileResponse) => {
        const previousAlias = this.currentAliasName;
        this.currentAliasName = response.aliasName;
        this.initialData.set(this.toFormData(response));
        if (previousAlias !== response.aliasName) {
          this.navigationService.navigate('/my-creations', 'communities', response.aliasName);
        }
      })
    );
  };

  onSuccess = () => {
    this.snackBar.open(this.translate.instant('community.edit.success'), 'Ok', { duration: 3000 });
  };

  private toFormData(community: CommunityProfileResponse): any {
    return {
      aliasName: community.aliasName,
      name: community.profile.name,
      description: community.profile.description ?? '',
      visibility: community.visibility,
      locationHint: community.locationHint ?? '',
      about: community.about ?? '',
      guidelines: community.guidelines ?? '',
      tags: community.tags ?? [],
    };
  }
}
