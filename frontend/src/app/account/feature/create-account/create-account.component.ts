import {Component, inject} from '@angular/core';
import {WheresLogoComponent} from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import {AccountService} from '../../data-access/account.service';
import {NewAccountDto} from '../../data-access/model/new-account.dto';
import {MatSnackBar} from '@angular/material/snack-bar';
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Observable} from "rxjs";

import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {NationalityService} from "../../../nationality/data-access/nationality.service";
import {TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'app-create-account',
  imports: [
    DynamicPageComponent
],
  templateUrl: './create-account.component.html',
  styleUrl: './create-account.component.css'
})
export class CreateAccountComponent {

  private accountService = inject(AccountService);
  private navigationService = inject(NavigationService);
  private _snackBar = inject(MatSnackBar);
  private nationalityService = inject(NationalityService);
  private translate = inject(TranslateService);

  get pageSteps(): PageConfigModel[] {
    return [
      {
        type: 'card',
        title: WheresLogoComponent,
        subtitle: this.translate.instant('auth.register.step1'),
      },
      {
        type: 'card',
        title: WheresLogoComponent,
        subtitle: this.translate.instant('auth.register.step2'),
      },
      {
        type: 'card',
        title: WheresLogoComponent,
        subtitle: this.translate.instant('auth.register.step3'),
        buttonMessage: this.translate.instant('auth.register.button')
      }
    ];
  }

  get formSteps(): FormConfigModel[] {
    return [
      {
        fields: [
          {
            name: 'firstName',
            type: 'text',
            label: this.translate.instant('auth.register.firstName'),
            appearance: 'fill',
            validators: [
              {type: 'required'}
            ],
          },
          {
            name: 'dateOfBirth',
            type: 'date',
            label: this.translate.instant('auth.register.dateOfBirth'),
            appearance: 'fill',
            validators: [
              {type: 'required'}
            ]
          },
          {
            name: 'gender',
            type: 'radio',
            label: this.translate.instant('auth.register.gender'),
            options: [
              {value: 'F', label: this.translate.instant('settings.securityDetail.female')},
              {value: 'M', label: this.translate.instant('settings.securityDetail.male')},
              {value: 'N', label: this.translate.instant('settings.securityDetail.notSpecified')}
            ],
            validators: [
              {type: 'required'}
            ]
          }
        ]
      },
      {
        fields: [
          {
            name: 'username',
            type: 'text',
            label: this.translate.instant('auth.register.email'),
            appearance: 'fill',
            validators: [
              {type: 'required'},
              {type: 'minLength', value: 6}
            ],
            hintTop: this.translate.instant('auth.register.emailHint')
          },
          {
            name: 'nationalityId',
            type: 'select',
            label: this.translate.instant('auth.register.nationality'),
            appearance: 'fill',
            dataSource: {
              type: 'remote',
              load: () => this.nationalityService.list()
            },
            validators: [
              {type: 'required'}
            ]
          },
        ]
      },
      {
        fields: [
          {
            name: 'password',
            type: 'password',
            label: this.translate.instant('auth.register.password'),
            appearance: 'fill',
            validators: [
              {type: 'required'},
              {type: 'minLength', value: 6}
            ]
          },
          {
            name: 'agrees',
            type: 'checkbox',
            label: this.translate.instant('auth.register.agreeTerms'),
            validators: [
              {type: 'requiredTrue'}
            ]
          }
        ]
      }
    ];
  }

  public saveData = (data: any): Observable<any> => {
    return this.accountService.create(data as NewAccountDto);
  };

  onSuccess = () => {
    this._snackBar.open(this.translate.instant('auth.register.successMessage'), 'Ok');
    this.navigationService.navigate('/login');
  };

  onError = () => {
    this._snackBar.open(this.translate.instant('auth.register.errorMessage'), 'Ok');
  }
}
