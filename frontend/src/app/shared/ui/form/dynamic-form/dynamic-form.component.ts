import {ChangeDetectorRef, Component, inject, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormFieldComponent} from "../form-field/form-field.component";
import {MatButton} from "@angular/material/button";
import {FormValidationService} from "../../../data-access/form-validation.service";
import {FormFactoryService} from "../../../data-access/form-factory.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {FormField} from "../../../data-access/model/form-field";
import {Observable} from "rxjs";

@Component({
  selector: 'dynamic-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    FormFieldComponent,
    MatButton
  ],
  templateUrl: './dynamic-form.component.html',
  styleUrl: './dynamic-form.component.css'
})
export class DynamicFormComponent implements OnInit, OnChanges {

  @Input() fields!: FormField | FormField[];
  @Input() saveData!: (data: any) => Observable<any>;
  @Input() initialData?: any;

  protected readonly Array = Array;

  private formValidationService: FormValidationService = inject(FormValidationService);
  private formFactoryService: FormFactoryService = inject(FormFactoryService);
  private _snackBar = inject(MatSnackBar);

  public form!: FormGroup;

  constructor(private cdr: ChangeDetectorRef) {
  }

  ngOnInit(): void {
    this.initForm();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['initialData'] && changes['initialData'].currentValue) {
      if (this.initialData) {
        setTimeout(() => {
          this.form.patchValue(this.initialData, {emitEvent: false});
          this.cdr.detectChanges();
        });
      }
    }
  }

  private initForm(): void {
    this.form = this.formFactoryService.createForm(this.fields);
  }

  onSubmit(): void {
    if (this.form.valid) {
      const currentValue = this.form.getRawValue();
      if (this.form.untouched || this.initialData && this.areValuesEqual(currentValue, this.initialData)) {
        this._snackBar.open('Igual.', 'Fechar');
        return;
      }
      this.saveData(this.form.getRawValue()).subscribe({
        next: () => {
          this._snackBar.open('Salvo com sucesso.', 'Ok');
          this.form.markAsPristine();
        },
        error: () => this._snackBar.open('Erro ao salvar.', 'Fechar'),
      });
    } else {
      this.formValidationService.validateAllFormFields(this.form);
    }
  }

  private areValuesEqual(currentValue: any, initialData: any): boolean {
    return JSON.stringify(currentValue) === JSON.stringify(initialData);
  }
}
