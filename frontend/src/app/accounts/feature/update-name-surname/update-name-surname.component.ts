import {Component, inject, OnInit} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {MatFormFieldModule} from "@angular/material/form-field";
import {MatIconModule} from "@angular/material/icon";
import {MatInputModule} from "@angular/material/input";
import {FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators} from "@angular/forms";
import {MatSnackBar} from "@angular/material/snack-bar";
import {AccountService} from "../../data-access/account.service";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {AccountBasicInformation} from "../../data-access/model/account-basic-information";

@Component({
  selector: 'update-name-surname',
  standalone: true,
  imports: [
    MatButtonModule,
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule
  ],
  templateUrl: './update-name-surname.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateNameSurnameComponent implements OnInit {

  private _snackBar = inject(MatSnackBar);
  private accountService = inject(AccountService);
  private navigationService = inject(NavigationService);

  firstName!: string;
  lastName!: string;
  form!: FormGroup;

  constructor(private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
    });
  }

  ngOnInit(): void {
    this.accountService.getAccountDetails().subscribe(data => {

      this.firstName = data.firstName;
      this.lastName = data.lastName;

      this.form.patchValue({
        firstName: data.firstName,
        lastName: data.lastName,
      });

    });
  }

  onSave(): void {

    if (this.firstName == this.form.value.firstName && this.lastName == this.form.value.lastName) {
      this._snackBar.open('Nome e sobrenome iguais.', 'Fechar');
      return;
    }

    this.accountService.patchBasicInformation(this.form.value as AccountBasicInformation).subscribe({
      next: () => {
        this._snackBar.open('Nome e sobrenome atualizado com sucesso.', 'Ok');
      },
      error: () => {
        this._snackBar.open('Erro ao atualizar nome e sobrenome.', 'Fechar');
      }
    });

  }

  toGoBack(): void {
    return this.navigationService.back();
  }
}
