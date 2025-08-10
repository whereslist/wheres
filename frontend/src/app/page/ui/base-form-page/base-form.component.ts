import {Directive, inject, Input, OnInit} from '@angular/core';
import {PageConfig} from "../../data-access/model/page-config";
import {FormConfig} from "../../../form/data-access/model/form-config";
import {Observable} from "rxjs";
import {FormGroup} from "@angular/forms";
import {FormValidationService} from "../../../form/data-access/form-validation.service";
import {FormFactoryService} from "../../../form/data-access/form-factory.service";
import {MatSnackBar} from "@angular/material/snack-bar";

@Directive()
export abstract class BaseFormPageComponent implements OnInit {

  @Input() pageConfig!: PageConfig;
  @Input() formConfig!: FormConfig;
  @Input() initialData?: any;
  @Input() saveData!: (data: any) => Observable<any>;
  @Input() onSuccess?: () => void;

  form!: FormGroup;
  selectedPhoto: File | null = null;

  protected formValidationService: FormValidationService = inject(FormValidationService);
  protected formFactory: FormFactoryService = inject(FormFactoryService);
  protected _snackBar: MatSnackBar = inject(MatSnackBar);

  ngOnInit(): void {
    this.form = this.formFactory.createForm(this.formConfig.fields);

    if (this.initialData) {
      this.form.patchValue(this.initialData);
    }
  }

  handleFormSubmit(): void {
    if (this.form.invalid) {
      this.formValidationService.validateAllFormFields(this.form);
      return;
    }

    if (!this.saveData) {
      console.error("A função 'saveData' não foi fornecida.");
      return;
    }

    const formData = this.form.getRawValue();
    let payload: any = formData;

    const hasPhotoField = this.formConfig.fields.some(f => f.type === 'photo');
    if (hasPhotoField && this.selectedPhoto) {
      const data = new FormData();
      Object.keys(formData).forEach(key => data.append(key, formData[key]));
      data.append('file', this.selectedPhoto);
      payload = data;
    }

    this.saveData(payload).subscribe({
      next: () => {
        if (this.onSuccess) {
          this.onSuccess();
        } else {
          this._snackBar.open('Salvo com sucesso.', 'Ok');
        }
        this.form.markAsPristine();
      },
      error: (err) => {
        this._snackBar.open('Erro.', 'Fechar');
        console.error(err);
      }
    });
  }

  handlePhotoSelection(file: File | null): void {
    this.selectedPhoto = file;
  }
}
