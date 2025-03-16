import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormFieldComponent} from "../form-field/form-field.component";
import {MatButton} from "@angular/material/button";
import {ChangeDetectorRef, Component, inject, Input, OnChanges, OnInit, SimpleChanges} from "@angular/core";
import {forkJoin, Observable} from "rxjs";
import {FormField} from "../../../data-access/model/form-field";
import {FormValidationService} from "../../../data-access/form-validation.service";
import {FormFactoryService} from "../../../data-access/form-factory.service";
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'dynamic-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    FormFieldComponent,
    MatButton
  ],
  templateUrl: './dynamic-form.component.html',
  styleUrls: ['./dynamic-form.component.css']
})
export class DynamicFormComponent implements OnInit, OnChanges {

  @Input() fields!: FormField | FormField[];
  @Input() saveData!: (data: any) => Observable<any>;
  @Input() initialData?: any;

  protected readonly Array = Array;

  private formValidationService: FormValidationService = inject(FormValidationService);
  private formFactoryService: FormFactoryService = inject(FormFactoryService);
  private _snackBar = inject(MatSnackBar);
  private cdr: ChangeDetectorRef = inject(ChangeDetectorRef);

  public form!: FormGroup;

  ngOnInit(): void {
    this.initForm();
    if (!this.initialData) {
      this.fetchInitialFieldData();
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['initialData'] && changes['initialData'].currentValue) {
      this.handleInitialDataChange();
    }
  }

  private initForm(): void {
    this.form = this.formFactoryService.createForm(this.fields);
  }

  private fetchInitialFieldData(): void {
    const fetchObservables = this.formFactoryService.createFetchObservables(this.fields);
    forkJoin(fetchObservables).subscribe((results: Array<{ [key: string]: any }>) => {
      this.patchFormWithInitialData(results);
    });
  }

  private patchFormWithInitialData(results: Array<{ [key: string]: any }>): void {
    const initialData = results.reduce((acc, result) => ({...acc, ...result}), {});
    this.form.patchValue(initialData, {emitEvent: false});
    this.cdr.detectChanges();
  }

  private handleInitialDataChange(): void {
    if (this.initialData) {
      setTimeout(() => {
        this.form.patchValue(this.initialData, {emitEvent: false});
        this.cdr.detectChanges();
      });
    } else {
      this.fetchInitialFieldData();
    }
  }

  onSubmit(): void {
    if (this.form.valid) {
      this.handleFormSubmission();
    } else {
      this.formValidationService.validateAllFormFields(this.form);
    }
  }

  private handleFormSubmission(): void {
    const currentValue = this.form.getRawValue();
    if (this.isFormUnchanged(currentValue)) {
      this._snackBar.open('Igual.', 'Fechar');
      return;
    }

    if (this.saveData) {
      this.saveData(currentValue).subscribe({
        next: () => this.onSaveSuccess(),
        error: () => this.onSaveError(),
      });
    } else {
      this.saveFieldData(currentValue);
    }
  }

  private isFormUnchanged(currentValue: any): boolean {
    return this.form.untouched || (this.initialData && this.areValuesEqual(currentValue, this.initialData));
  }

  private saveFieldData(currentValue: any): void {
    const saveObservables = this.formFactoryService.createSaveObservables(this.fields, currentValue);
    forkJoin(saveObservables).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  private onSaveSuccess(): void {
    this._snackBar.open('Salvo com sucesso.', 'Ok');
    this.form.markAsPristine();
  }

  private onSaveError(): void {
    this._snackBar.open('Erro ao salvar.', 'Fechar');
  }

  private areValuesEqual(currentValue: any, initialData: any): boolean {
    return JSON.stringify(currentValue) === JSON.stringify(initialData);
  }
}
