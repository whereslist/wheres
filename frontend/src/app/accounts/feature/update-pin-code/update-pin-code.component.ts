import {Component, inject} from '@angular/core';
import {FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {MatSnackBar} from '@angular/material/snack-bar';
import {GoBackButtonComponent} from "../../../shared/ui/go-back-button/go-back-button.component";
import {NavigationService} from "../../../shared/data-access/navigation.service";

@Component({
  selector: 'update-pin-code',
  standalone: true,
  imports: [
    MatButtonModule,
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
    GoBackButtonComponent
  ],
  templateUrl: './update-pin-code.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdatePinCodeComponent {

  private _snackbar = inject(MatSnackBar);
  private navigationService = inject(NavigationService);
  private accountSecurityDetailService = inject(AccountSecurityDetailService);

  form!: FormGroup;
  hidePinCode = true;

  constructor(private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      pinCode: ['', Validators.required]
    });
  }

  onSave(): void {

    if (this.form.value.pinCode == '') {
      this._snackbar.open('Código de quatro dígitos não pode ser vazio.', 'Fechar');
      return;
    }

    this.accountSecurityDetailService.patchPinCode(this.form.value).subscribe(
      {
        next: () => {
          this._snackbar.open('Código de quatro dígitos salvo com sucesso.', 'Ok');
          this.toGoBack();
        },
        error: () => {
          this._snackbar.open('Erro ao salvar pin code.', 'Fechar');
        }
      });
  }

  toGoBack(): void {
    return this.navigationService.back();
  }

}
