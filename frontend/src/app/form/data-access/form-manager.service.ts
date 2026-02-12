import {inject, Injectable} from '@angular/core';
import {FormGroup} from '@angular/forms';
import {Observable} from 'rxjs';
import {MatSnackBar} from '@angular/material/snack-bar';
import {FormFieldModel} from './model/form-field.model';
import {FormFactoryService} from './form-factory.service';
import {FormValidationService} from './form-validation.service';
import {FormConfigModel} from "./model/form-config.model";
import {TranslateService} from "@ngx-translate/core";

@Injectable()
export class FormManager {
  form!: FormGroup;
  selectedPhoto: File | null = null;

  private translate = inject(TranslateService);

  constructor(
    private formFactory: FormFactoryService,
    private formValidationService: FormValidationService,
    private _snackBar: MatSnackBar
  ) {
  }

  initialize(fields: FormFieldModel[], initialData?: any): void {
    this.form = this.formFactory.createForm(fields);
    if (initialData) {
      this.form.patchValue(initialData);
    }
  }

  handlePhotoSelection(file: File | null): void {
    this.selectedPhoto = file;
  }

  handleSubmit(
    formConfig: FormConfigModel,
    saveDataFn: (data: any) => Observable<any>,
    onSuccessFn?: () => void,
    onErrorFn?: () => void
  ): void {
    if (this.form.invalid) {
      this.formValidationService.validateAllFormFields(this.form);
      return;
    }

    if (!saveDataFn) {
      console.error("saveData function was not provided.");
      return;
    }

    const formData = this.form.getRawValue();
    let payload: any = formData;

    const hasPhotoField = formConfig.fields.some(f => f.type === 'photo');
    if (hasPhotoField && this.selectedPhoto) {
      const data = new FormData();
      Object.keys(formData).forEach(key => data.append(key, formData[key]));
      data.append('file', this.selectedPhoto);
      payload = data;
    }

    saveDataFn(payload).subscribe({
      next: () => {
        if (onSuccessFn) {
          onSuccessFn();
        } else {
          this._snackBar.open(this.translate.instant('form.savedSuccess'), 'Ok');
        }
        this.form.markAsPristine();
      },
      error: (err) => {
        if (onErrorFn) {
          onErrorFn();
        } else {
          this._snackBar.open(this.translate.instant('form.saveError'), this.translate.instant('form.close'));
        }
        console.error(err);
      }
    });
  }
}
