import {Component, OnInit, inject} from '@angular/core';
import {FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {Router} from '@angular/router';

import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatRadioModule} from '@angular/material/radio';
import {MatIconModule} from '@angular/material/icon';
import {PersonService} from 'src/app/persons/data-access/person.service';
import {Location} from '@angular/common';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'update-alias',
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
  templateUrl: './update-alias.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateAliasComponent implements OnInit {

  private personService = inject(PersonService);
  private navigationService = inject(NavigationService);
  private _snackBar = inject(MatSnackBar);

  personAlias!: string;
  form!: FormGroup;

  constructor(private router: Router, private location: Location, private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      aliasName: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.personService.getCurrentPerson().subscribe(data => {
      this.personAlias = data.aliasName;
      this.form.patchValue({
        aliasName: data.aliasName
      });
    });
  }

  onSave(): void {
    this.personService.patchAliasName(this.form.value).subscribe(
      {
        next: () => {
          this._snackBar.open('Apelido atualizado com sucesso.', 'Ok');
        },
        error: () => {
          this._snackBar.open('Erro ao atualizar apelido.', 'Fechar');
        }
      });
  }

  toGoBack(): void {
    return this.navigationService.back();
  }

}
