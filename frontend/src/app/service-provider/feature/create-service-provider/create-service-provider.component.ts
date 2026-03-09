import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { PageConfigModel } from '../../../page/data-access/model/page-config.model';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { DynamicPageComponent } from '../../../page/ui/dynamic-page/dynamic-page.component';
import { ServiceProviderApiService } from '../../data-access/service-provider-api.service';

@Component({
  selector: 'app-create-service-provider',
  imports: [DynamicPageComponent, TranslateModule],
  templateUrl: './create-service-provider.component.html',
  styleUrl: './create-service-provider.component.css'
})
export class CreateServiceProviderComponent {

  private api = inject(ServiceProviderApiService);
  private router = inject(Router);
  private snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('serviceProvider.create.title'),
      description: this.translate.instant('serviceProvider.create.subtitle'),
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'displayName',
          type: 'text',
          label: this.translate.instant('serviceProvider.form.displayName'),
          iconPrefix: 'badge',
          appearance: 'fill',
          validators: [{ type: 'required' }, { type: 'maxLength', value: 100 }]
        },
        {
          name: 'bio',
          type: 'textarea',
          label: this.translate.instant('serviceProvider.form.description'),
          appearance: 'fill',
          validators: [{ type: 'maxLength', value: 300 }]
        },
        {
          name: 'contactPhone',
          type: 'text',
          label: this.translate.instant('serviceProvider.form.contactPhone'),
          iconPrefix: 'phone',
          appearance: 'fill',
        },
        {
          name: 'contactEmail',
          type: 'text',
          label: this.translate.instant('serviceProvider.form.contactEmail'),
          iconPrefix: 'email',
          appearance: 'fill',
          validators: [{ type: 'email' }, { type: 'maxLength', value: 255 }]
        },
      ]
    };
  }

  handleSubmit(formValue: Record<string, any>): void {
    this.api.create({
      name: formValue['displayName'],
      description: formValue['bio'] || undefined,
      contactPhone: formValue['contactPhone'] || undefined,
      contactEmail: formValue['contactEmail'] || undefined,
    }).subscribe({
      next: (profile) => {
        this.snackBar.open(
          this.translate.instant('serviceProvider.create.success'), 'Ok', { duration: 3000 }
        );
        this.router.navigate(['/', profile.aliasName]);
      },
      error: (err) => {
        const msg = err?.status === 409
          ? this.translate.instant('serviceProvider.create.alreadyExists')
          : this.translate.instant('common.error');
        this.snackBar.open(msg, 'Ok', { duration: 4000 });
      }
    });
  }
}
