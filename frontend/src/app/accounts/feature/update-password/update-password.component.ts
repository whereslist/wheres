import {Component, inject} from '@angular/core';
import {FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {MatRadioModule} from '@angular/material/radio';
import {Router} from '@angular/router';
import {AccountService} from '../../data-access/account.service';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {MatSnackBar} from "@angular/material/snack-bar";
import {PasswordRequest} from "../../../core/data-access/model/password-request";

@Component({
  selector: 'app-update-password',
  standalone: true,
  imports: [MatButtonModule, ReactiveFormsModule, FormsModule, MatFormFieldModule, MatInputModule, MatRadioModule, MatIconModule],
  templateUrl: './update-password.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdatePasswordComponent {

  private navigationService = inject(NavigationService);
  private accountService = inject(AccountService);
  private _snackBar = inject(MatSnackBar);

  form!: FormGroup;
  hidePassword = true;
  hideConfirmPassword = true;

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    });
  }

  onSave(): void {

    if (this.form.value.password == '' || this.form.value.confirmPassword == '') {
      this._snackBar.open('As senhas não podem ser vazias.', 'Fechar');
      return;
    }

    if (this.form.value.password !== this.form.value.confirmPassword) {
      this._snackBar.open('As senhas não coincidem.', 'Fechar');
      return;
    }

    this.accountService.patchPassword(this.form.value as PasswordRequest).subscribe(
      {
        next: () => {
          this._snackBar.open('Senha atualizada com sucesso.', 'Ok');
        },
        error: () => {
          this._snackBar.open('Senha inválida. Tente novamente.', 'Fechar');
        }
      });
  }

  toGoBack(): void {
    return this.navigationService.back();
  }

}
