import {Component, inject, OnInit} from '@angular/core';
import {MatSnackBar} from "@angular/material/snack-bar";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators} from "@angular/forms";
import {Router} from "@angular/router";
import {PersonResponse} from "../../../persons/data-access/person-response";
import {PersonService} from "../../../persons/data-access/person.service";
import {MatFormFieldModule} from "@angular/material/form-field";
import {MatInputModule} from "@angular/material/input";
import {MatIconModule} from "@angular/material/icon";
import {MatButtonModule} from "@angular/material/button";

@Component({
  selector: 'update-public-name',
  standalone: true,
  imports: [
    MatButtonModule,
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule
  ],
  templateUrl: './update-public-name.component.html',
  styleUrl: './update-public-name.component.css'
})
export class UpdatePublicNameComponent implements OnInit {

  private _snackBar = inject(MatSnackBar);
  private personService = inject(PersonService);
  private navigationService = inject(NavigationService);

  person!: PersonResponse;
  form!: FormGroup;

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      publicName: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.personService.getCurrentPerson().subscribe(data => {
      this.person = data;
      this.form.patchValue({
        publicName: data.name,
      });
    });
  }

  onSave(): void {

    if (this.person.name == this.form.value.publicName) {
      this._snackBar.open('Nome igual.', 'Fechar');
      return;
    }

    this.personService.patchPublicName(this.form.value.publicName as string).subscribe(
      {
        next: () => {
          this._snackBar.open('Nome atualizado com sucesso.', 'Ok');
        },
        error: () => {
          this._snackBar.open('Erro ao atualizar nome.', 'Fechar');
        }
      });
  }

  toGoBack(): void {
    return this.navigationService.back();
  }
}
