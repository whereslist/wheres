import {Component, inject, Input, OnInit, ViewChild} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {FormGroup, FormsModule, ReactiveFormsModule} from "@angular/forms";
import {MatFormFieldModule} from "@angular/material/form-field";
import {MatInputModule} from "@angular/material/input";
import {MatRadioModule} from "@angular/material/radio";
import {MatIconModule} from "@angular/material/icon";
import {Observable} from "rxjs";
import {MatSnackBar} from "@angular/material/snack-bar";
import {NavigationService} from "../../data-access/navigation.service";
import {DynamicFormComponent} from "../form/dynamic-form/dynamic-form.component";
import {FormField} from "../../data-access/model/form-field";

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
    DynamicFormComponent,
  ],
  templateUrl: './update-form.component.html',
  styleUrl: './update-form.component.css'
})
export class UpdateFormComponent implements OnInit {

  @Input() title!: string;
  @Input() description!: string;
  @Input() footer!: string;
  @Input() fields!: FormField[];
  @Input() fetchData!: () => Observable<any>;
  @Input() saveData!: (data: any) => Observable<any>;

  @ViewChild(DynamicFormComponent) dynamicForm!: DynamicFormComponent;

  private navigationService = inject(NavigationService);
  private _snackBar = inject(MatSnackBar);

  public data: any;

  ngOnInit(): void {
    this.fetchData().subscribe(data => this.data = data);
  }

  submitForm(): void {
    this.dynamicForm.onSubmit();
  }

  onFormSubmit(form: FormGroup): void {
    const currentValue = form.getRawValue();
    if (form.untouched || this.areValuesEqual(currentValue, this.data)) {
      this._snackBar.open('Igual.', 'Fechar');
      return;
    }

    this.saveData(form.getRawValue()).subscribe({
      next: () => {
        this._snackBar.open('Salvo com sucesso.', 'Ok');
        form.markAsPristine();
        this.data = currentValue;
      },
      error: () => this._snackBar.open('Erro ao salvar.', 'Fechar'),
    });
  }

  toGoBack(): void {
    this.navigationService.back();
  }

  private areValuesEqual(currentValue: any, initialData: any): boolean {
    return JSON.stringify(currentValue) === JSON.stringify(initialData);
  }

}
