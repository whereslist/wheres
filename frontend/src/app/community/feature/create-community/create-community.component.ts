import { Component, inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { PageConfigModel } from '../../../page/data-access/model/page-config.model';
import { DynamicPageComponent } from '../../../page/ui/dynamic-page/dynamic-page.component';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { CommunityApiService } from '../../data-access/community-api.service';
import { CreateCommunityDto } from '../../data-access/model/community.model';

@Component({
  selector: 'app-create-community',
  imports: [DynamicPageComponent, TranslateModule],
  templateUrl: './create-community.component.html',
  styleUrl: './create-community.component.css'
})
export class CreateCommunityComponent {

  private readonly communityApi = inject(CommunityApiService);
  private readonly navigationService = inject(NavigationService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly translate = inject(TranslateService);

  private createdAliasName: string | null = null;

  get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('community.create.title'),
      description: this.translate.instant('community.create.subtitle'),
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
          hintText: this.translate.instant('community.form.aliasHint'),
          validators: [
            { type: 'required' },
            { type: 'minLength', value: 3 },
            { type: 'maxLength', value: 30 },
            { type: 'pattern', value: '^[a-zA-Z0-9_\\-.]+$' }
          ],
          asyncValidators: [{ type: 'aliasAvailable' }]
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
          defaultValue: 'PUBLIC',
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
          maxItems: 5,
          placeholder: this.translate.instant('community.form.tagsPlaceholder'),
        }
      ]
    };
  }

  saveData = (data: any): Observable<any> => {
    const dto: CreateCommunityDto = {
      aliasName: data.aliasName?.trim(),
      name: data.name?.trim(),
      description: data.description?.trim() || undefined,
      about: data.about?.trim() || undefined,
      guidelines: data.guidelines?.trim() || undefined,
      locationHint: data.locationHint?.trim() || undefined,
      visibility: data.visibility ?? 'PUBLIC',
      tags: Array.isArray(data.tags) ? data.tags : []
    };

    return this.communityApi.create(dto).pipe(
      tap(response => this.createdAliasName = response.aliasName)
    );
  };

  onSuccess = () => {
    this.snackBar.open(this.translate.instant('community.create.success'), 'Ok', { duration: 3000 });
    if (this.createdAliasName) {
      this.navigationService.navigate('/', this.createdAliasName);
    } else {
      this.navigationService.navigate('/feed');
    }
  };
}
