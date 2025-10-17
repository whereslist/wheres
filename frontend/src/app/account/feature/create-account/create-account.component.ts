import {Component, inject} from '@angular/core';
import {WheresLogoComponent} from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import {AccountService} from '../../data-access/account.service';
import {NewAccountDto} from '../../data-access/model/new-account.dto';
import {MatSnackBar} from '@angular/material/snack-bar';
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Observable} from "rxjs";
import {CommonModule} from "@angular/common";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {NationalityService} from "../../../nationality/data-access/nationality.service";

@Component({
  selector: 'app-create-account',
  imports: [
    CommonModule,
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

  pageSteps: PageConfigModel[] = [
    {
      type: 'card',
      title: WheresLogoComponent,
      subtitle: 'Informações pessoais',
    },
    {
      type: 'card',
      title: WheresLogoComponent,
      subtitle: 'Informações de login',
    },
    {
      type: 'card',
      title: WheresLogoComponent,
      subtitle: 'Recuperação e termos',
      buttonMessage: 'Cadastrar'
    }
  ];

  formSteps: FormConfigModel[] = [
    {
      fields: [
        {
          name: 'firstName',
          type: 'text',
          label: 'Primeiro nome',
          appearance: 'fill',
          validators: [
            {type: 'required'}
          ],
        },
        {
          name: 'dateOfBirth',
          type: 'date',
          label: 'Data de nascimento',
          appearance: 'fill',
          validators: [
            {type: 'required'}
          ]
        },
        {
          name: 'gender',
          type: 'radio',
          label: 'Gênero',
          options: [
            {value: 'F', label: 'Feminino'},
            {value: 'M', label: 'Masculino'},
            {value: 'N', label: 'Não informado'}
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
          label: 'E-mail',
          appearance: 'fill',
          validators: [
            {type: 'required'},
            {type: 'minLength', value: 6}
          ],
          hintTop: 'O seu e-mail é único. Você sempre vai usar para entrar.'
        },
        {
          name: 'nationalityId',
          type: 'select',
          label: 'Nacionalidade',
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
          label: 'Senha',
          appearance: 'fill',
          validators: [
            {type: 'required'},
            {type: 'minLength', value: 6}
          ]
        },
        {
          name: 'agrees',
          type: 'checkbox',
          label: 'Concordo com os termos de uso',
          validators: [
            {type: 'requiredTrue'}
          ]
        }
      ]
    }
  ];

  public saveData = (data: any): Observable<any> => {
    return this.accountService.create(data as NewAccountDto);
  };

  onSuccess = () => {
    this._snackBar.open('Conta criada com sucesso.', 'Ok');
    this.navigationService.navigate('/login');
  };

  onError = () => {
    this._snackBar.open('Falha ao criar uma conta.', 'Fechar');
  }
}
