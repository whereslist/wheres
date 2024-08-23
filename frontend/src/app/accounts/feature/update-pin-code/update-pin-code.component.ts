import { Component, OnInit, inject } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { Router } from '@angular/router';
import { AccountService } from '../../data-access/account.service';
import { AccountSecurityDetailService } from '../../data-access/account-secury-detail.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'update-pin-code',
  standalone: true,
  imports: [
    MatButtonModule,
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatRadioModule,
    MatIconModule
  ],
  templateUrl: './update-pin-code.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdatePinCodeComponent {
  form!: FormGroup;
  hidePinCode = true;
  private navigationService = inject(NavigationService);
  private _snackbar = inject(MatSnackBar);

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountService: AccountService, private accountSecurityDetailService: AccountSecurityDetailService) {
    this.form = this.formBuilder.group({
      pinCode: ['', Validators.required]
    });
  }

  onSave(): void {
    this.accountSecurityDetailService.patchPinCode(this.form.value).subscribe(
      {
        next: () => {
          this._snackbar.open('Pin code salvo com sucesso', 'Ok');
          this.navigationService.goBack();
        },
        error: () => {
          this._snackbar.open('Erro ao salvar pin code', 'Fechar');
        }
      });
  }

  goBack(): void {
    return this.navigationService.goBack();
  }

}
