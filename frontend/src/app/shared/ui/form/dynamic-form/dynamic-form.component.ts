import {ChangeDetectorRef, Component, inject, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormFieldComponent} from "../form-field/form-field.component";
import {MatButton} from "@angular/material/button";
import {FormValidationService} from "../../../data-access/form-validation.service";
import {FormFactoryService} from "../../../data-access/form-factory.service";
import {Observable} from "rxjs";
import {MatSnackBar} from "@angular/material/snack-bar";
import {FormConfig} from "../../../data-access/model/form-config";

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

  @Input() formConfig!: FormConfig;
  @Input() initialData!: any;
  @Input() saveData!: (data: any) => Observable<any>;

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
      setTimeout(() => {
        this.form.patchValue(this.initialData, {emitEvent: false});
        this.cdr.detectChanges();
      });
    }
  }

  private initForm(): void {
    this.form = this.formFactoryService.createForm(this.formConfig.fields);
  }

  onSubmit(): void {
    if (this.form.valid) {
      const currentValue = this.form.getRawValue();
      if (this.form.untouched || this.areValuesEqual(currentValue, this.initialData)) {
        this._snackBar.open('Igual.', 'Fechar');
        return;
      }
      this.saveData(this.form.getRawValue()).subscribe({
        next: () => {
          this._snackBar.open('Salvo com sucesso.', 'Ok');
          this.form.markAsPristine();
          this.initialData = currentValue;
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
