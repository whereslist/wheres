import {Component, inject, Input, OnInit} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators} from "@angular/forms";
import {MatFormFieldModule} from "@angular/material/form-field";
import {MatInputModule} from "@angular/material/input";
import {MatRadioModule} from "@angular/material/radio";
import {MatIconModule} from "@angular/material/icon";
import {Observable} from "rxjs";
import {MatSnackBar} from "@angular/material/snack-bar";
import {NavigationService} from "../../data-access/navigation.service";

@Component({
  selector: 'update-form',
  standalone: true,
  imports: [
    MatButtonModule,
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatRadioModule,
    MatIconModule,
  ],
  templateUrl: './update-form.component.html',
  styleUrl: './update-form.component.css'
})
export class UpdateFormComponent implements OnInit {
  @Input() title!: string;
  @Input() description!: string;
  @Input() footer!: string;
  @Input() fields!: { name: string; type: string; label: string; options?: { value: string; label: string }[] }[];
  @Input() fetchData!: () => Observable<any>;
  @Input() saveData!: (data: any) => Observable<any>;

  private _snackBar = inject(MatSnackBar);
  private navigationService = inject(NavigationService);

  form!: FormGroup;

  constructor(private formBuilder: FormBuilder) {
  }

  ngOnInit(): void {
    const controls = this.fields.reduce((acc, field) => {
      acc[field.name] = ['', Validators.required];
      return acc;
    }, {} as { [key: string]: any });

    this.form = this.formBuilder.group(controls);

    this.fetchData().subscribe((data) => {
      this.form.patchValue(data);
    });
  }

  onSave(): void {
    if (this.form.untouched) {
      this._snackBar.open('Igual.', 'Fechar');
      return;
    }

    this.saveData(this.form.value).subscribe({
      next: () => this._snackBar.open('Atualizado com sucesso.', 'Ok'),
      error: () => this._snackBar.open('Erro ao atualizar.', 'Fechar'),
    });
  }

  toGoBack(): void {
    this.navigationService.back();
  }
}

