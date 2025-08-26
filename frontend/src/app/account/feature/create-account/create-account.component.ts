import {Component, inject} from '@angular/core';
import {WheresLogoComponent} from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import {AccountService} from '../../data-access/account.service';
import {NewAccountDto} from '../../data-access/model/new-account.dto';
import {MatSnackBar} from '@angular/material/snack-bar';
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {PageConfig} from "../../../page/data-access/model/page-config";
import {FormConfig} from "../../../form/data-access/model/form-config";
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

  pageSteps: PageConfig[] = [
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

  formSteps: FormConfig[] = [
    {
      fields: [
        {
          name: 'firstName',
          type: 'text',
          label: 'Primeiro nome',
          appearance: 'fill',
          validators: [
            {type: 'required'}
          ]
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
          name: 'personAliasName',
          type: 'text',
          label: 'Apelido',
          appearance: 'fill',
          validators: [
            {type: 'required'}
          ],
          asyncValidators: [
            {
              type: 'aliasAvailable',
            }
          ],
          textPrefix: '&',
        },
        {
          name: 'nationalityId',
          type: 'select',
          label: 'Nacionalidade',
          appearance: 'fill',
          items: () => this.nationalityService.list(),
          validators: [
            {type: 'required'}
          ]
        },
        {
          name: 'username',
          type: 'text',
          label: 'Nome de usuário',
          appearance: 'fill',
          validators: [
            {type: 'required'},
            {type: 'minLength', value: 6}
          ],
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
          name: 'pinCode',
          type: 'password',
          label: 'Código PIN de 4 dígitos',
          appearance: 'fill',
          validators: [
            {type: 'required'},
            {type: 'minLength', value: 4},
            {type: 'maxLength', value: 4},
            {type: 'pattern', value: '[0-9]{4}', message: 'O código deve conter apenas números'}
          ],
          hintNumber: 4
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
