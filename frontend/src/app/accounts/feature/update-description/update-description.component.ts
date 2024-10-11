import {Component, inject, OnInit} from '@angular/core';
import {FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators} from "@angular/forms";
import {MatButtonModule} from "@angular/material/button";
import {MatFormFieldModule} from "@angular/material/form-field";
import {MatIconModule} from "@angular/material/icon";
import {MatInputModule} from "@angular/material/input";
import {MatSnackBar} from "@angular/material/snack-bar";
import {PersonService} from "../../../persons/data-access/person.service";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {PersonResponse} from "../../../persons/data-access/person-response";

@Component({
  selector: 'update-description',
  standalone: true,
  imports: [
    MatButtonModule,
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule
  ],
  templateUrl: './update-description.component.html',
  styleUrl: './update-description.component.css'
})
export class UpdateDescriptionComponent implements OnInit {

  private _snackBar = inject(MatSnackBar);
  private personService = inject(PersonService);
  private navigationService = inject(NavigationService);

  person!: PersonResponse;
  form!: FormGroup;

  constructor(private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      description: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.personService.getCurrentPerson().subscribe(data => {
      this.person = data;
      this.form.patchValue({
        description: data.description,
      });
    });
  }

  onSave(): void {

    if (this.person.description == this.form.value.description) {
      this._snackBar.open('Descrição igual.', 'Fechar');
      return;
    }

    this.personService.patchDescription(this.form.value.description as string).subscribe(
      {
        next: () => {
          this._snackBar.open('Descrição atualizada com sucesso.', 'Ok');
        },
        error: () => {
          this._snackBar.open('Erro ao atualizar descrição.', 'Fechar');
        }
      });
  }

  toGoBack(): void {
    return this.navigationService.back();
  }
}
