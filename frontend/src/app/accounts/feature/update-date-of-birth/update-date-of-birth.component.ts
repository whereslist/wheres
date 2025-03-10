import {Component, inject, OnInit} from '@angular/core';
import {FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {AccountService} from '../../data-access/account.service';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'app-update-date-of-birth',
  standalone: true,
  imports: [
    MatButtonModule,
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule
  ],
  templateUrl: './update-date-of-birth.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateDateOfBirthComponent implements OnInit {

  private _snackBar = inject(MatSnackBar);
  private navigationService = inject(NavigationService);
  private accountService = inject(AccountService);
  private accountSecurityDetailService = inject(AccountSecurityDetailService);

  dateOfBirth!: string;
  form!: FormGroup;

  constructor(private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      dateOfBirth: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.accountService.getAccountDetails().subscribe(data => {
      this.dateOfBirth = data.dateOfBirth;
      this.form.patchValue({
        dateOfBirth: data.dateOfBirth
      });
    });
  }

  onSave(): void {

    if (this.dateOfBirth == this.form.value.dateOfBirth) {
      this._snackBar.open('Data de nascimento igual.', 'Fechar');
      return;
    }

    this.accountSecurityDetailService.patchDateOfBirth(this.form.value).subscribe(
      {
        next: () => {
          this._snackBar.open('Data de nascimento atualizado com sucesso.', 'Ok');
        },
        error: () => {
          this._snackBar.open('Erro ao atualizar data de nascimento.', 'Fechar');
        }
      });
  }

  toGoBack(): void {
    return this.navigationService.back();
  }
}
