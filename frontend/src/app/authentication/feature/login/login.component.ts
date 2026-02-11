import {Component, inject, OnInit, OnDestroy} from '@angular/core';
import {MatCardModule} from '@angular/material/card';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {WheresLogoComponent} from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import {MatButtonModule} from '@angular/material/button';
import {ReactiveFormsModule} from '@angular/forms';
import {AuthenticationService} from "../../data-access/authentication.service";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Observable, Subscription} from "rxjs";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {TranslateModule, TranslateService} from "@ngx-translate/core";

@Component({
    selector: 'app-login',
    imports: [
        MatButtonModule,
        MatIconModule,
        MatInputModule,
        MatCardModule,
        ReactiveFormsModule,
        MatFormFieldModule,
        DynamicPageComponent,
        TranslateModule
    ],
    templateUrl: './login.component.html',
    styleUrl: './login.component.css'
})
export class LoginComponent implements OnInit, OnDestroy {

  private authenticationService = inject(AuthenticationService);
  private translate = inject(TranslateService);
  private langChangeSub!: Subscription;

  public pageConfig!: PageConfigModel;
  formConfig!: FormConfigModel;

  ngOnInit(): void {
    this.buildConfigs();
    this.langChangeSub = this.translate.onLangChange.subscribe(() => {
      this.buildConfigs();
    });
  }

  ngOnDestroy(): void {
    if (this.langChangeSub) {
      this.langChangeSub.unsubscribe();
    }
  }

  private buildConfigs(): void {
    this.pageConfig = {
      type: 'card',
      subtitle: this.translate.instant('auth.login.subtitle'),
      title: WheresLogoComponent,
      buttonMessage: this.translate.instant('auth.login.button')
    };

    this.formConfig = {
      fields: [
        {
          name: 'username',
          type: 'text',
          label: this.translate.instant('auth.login.email'),
          appearance: 'fill',
          hideMessageValidation: true,
          validators: [
            {type: 'required'}
          ],
          placeholder: this.translate.instant('auth.login.emailPlaceholder')
        },
        {
          name: 'password',
          type: 'password',
          label: this.translate.instant('auth.login.password'),
          appearance: 'fill',
          hideMessageValidation: true,
          validators: [
            {type: 'required'}
          ],
          placeholder: this.translate.instant('auth.login.passwordPlaceholder')
        }
      ]
    };
  }

  public saveData = (data: any): Observable<any> => {
    return this.authenticationService.login(data)
  };

  onSuccess = () => {
    window.location.href = '/feed';
  }
}
