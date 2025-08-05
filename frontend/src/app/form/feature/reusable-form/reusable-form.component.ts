import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatButtonModule} from "@angular/material/button";
import {ChangeDetectorRef, Component, inject, Input, OnChanges, OnInit, SimpleChanges} from "@angular/core";
import {forkJoin, Observable} from "rxjs";
import {FormField} from "../../data-access/model/form-field";
import {FormValidationService} from "../../data-access/form-validation.service";
import {FormFactoryService} from "../../data-access/form-factory.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {ControlAutocompleteComponent} from "../../ui/control-autocomplete/control-autocomplete.component";
import {FormCheckboxComponent} from "../../ui/control-checkbox/form-checkbox.component";
import {ControlPasswordComponent} from "../../ui/control-password/control-password.component";
import {FormPhotoComponent} from "../../ui/control-photo/form-photo.component";
import {FormRadioGroupComponent} from "../../ui/control-radio-group/form-radio-group.component";
import {FormSelectComponent} from "../../ui/control-select/form-select.component";
import {ControlTextInputComponent} from "../../ui/control-text-input/control-text-input.component";

@Component({
  selector: 'app-reusable-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    ControlAutocompleteComponent,
    FormCheckboxComponent,
    ControlPasswordComponent,
    FormPhotoComponent,
    FormRadioGroupComponent,
    FormSelectComponent,
    ControlTextInputComponent
  ],
  templateUrl: './reusable-form.component.html',
  styleUrls: ['./reusable-form.component.css']
})
export class ReusableFormComponent implements OnInit, OnChanges {

  @Input() fields!: FormField | FormField[];
  @Input() saveData!: (data: any) => Observable<any>;
  @Input() initialData?: any;
  @Input() onSuccess?: (() => void) | undefined;
  @Input() onErrorMessage?: string | undefined;

  protected readonly Array = Array;

  public form!: FormGroup;

  private formValidationService: FormValidationService = inject(FormValidationService);
  private formFactoryService: FormFactoryService = inject(FormFactoryService);
  private _snackBar: MatSnackBar = inject(MatSnackBar);
  private cdr: ChangeDetectorRef = inject(ChangeDetectorRef);
  private selectedPhoto: File | null = null;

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

  public onSubmit(): void {
    if (this.form.valid) {
      this.handleFormSubmission();
    } else {
      this.formValidationService.validateAllFormFields(this.form);
    }
  }

  public onPhotoSelected(file: File | null): void {
    this.selectedPhoto = file;
  }

  private initForm(): void {
    this.form = this.createForm();
  }

  private createForm(): FormGroup {
    return this.formFactoryService.createForm(this.fields);
  }

  private fetchInitialFieldData(): void {
    const fetchObservables = this.formFactoryService.createFetchObservables(this.fields);
    forkJoin(fetchObservables).subscribe((results: Array<{ [key: string]: any }>) => {
      this.patchFormWithInitialData(results);
    });
  }

  private mergeResults(results: Array<{ [key: string]: any }>): any {
    return results.reduce((acc, result) => ({...acc, ...result}), {});
  }

  private patchFormWithInitialData(results: Array<{ [key: string]: any }>): void {
    const initialData = this.mergeResults(results);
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

  private isPhotoField(fields: FormField | FormField[]): boolean {
    return Array.isArray(fields) ? fields.some(field => field.type === 'photo') : fields.type === 'photo';
  }

  private handleFormSubmission(): void {
    const currentValue = this.form.getRawValue();
    let payload: any;

    const isPhotoField = this.isPhotoField(this.fields);

    if (isPhotoField && this.selectedPhoto) {
      const formData = new FormData();
      Object.keys(currentValue || {}).forEach((key) => {
        formData.append(key, currentValue[key]);
      });
      formData.append('file', this.selectedPhoto);
      payload = formData;
    } else {
      if (this.isFormUnchanged(currentValue)) {
        this._snackBar.open('Igual.', 'Fechar');
        return;
      }
      payload = currentValue;
    }

    if (this.saveData) {
      this.saveData(payload).subscribe({
        next: () => this.onSaveSuccess(),
        error: () => this.onSaveError(),
      });
    } else {
      this.saveFieldData(payload);
    }
  }

  private isFormUnchanged(currentValue: any): boolean {
    return this.form.untouched || (this.initialData && this.areValuesEqual(currentValue, this.initialData));
  }

  private saveFieldData(value: any): void {
    const saveObservables = this.formFactoryService.createSaveObservables(this.fields, value);
    forkJoin(saveObservables).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  private onSaveSuccess(): void {
    if (this.onSuccess) {
      this.onSuccess();
    } else {
      this._snackBar.open('Salvo com sucesso.', 'Ok');
    }
    this.form.markAsPristine();
  }

  private onSaveError(): void {
    if (this.onErrorMessage) {
      this._snackBar.open(this.onErrorMessage, 'Fechar');
    } else {
      this._snackBar.open('Erro ao salvar.', 'Fechar');
    }
  }

  private areValuesEqual(currentValue: any, initialData: any): boolean {
    return Object.entries(currentValue).every(([key, value]) => initialData[key] === value);
  }

}
