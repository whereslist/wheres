import { Injectable } from '@angular/core';
import {
  AbstractControl,
  UntypedFormArray,
  UntypedFormControl,
  UntypedFormGroup,
  ValidationErrors,
  ValidatorFn
} from '@angular/forms';

@Injectable({
  providedIn: 'root'
})
export class FormValidationService {

  /**
   * Marks all form fields as touched to trigger validation messages.
   * @param formGroup - The FormGroup or FormArray to validate.
   */
  validateAllFormFields(formGroup: UntypedFormGroup | UntypedFormArray): void {
    Object.keys(formGroup.controls).forEach(field => {
      const control = formGroup.get(field);
      if (control instanceof UntypedFormControl) {
        control.markAsTouched({ onlySelf: true });
      } else if (control instanceof UntypedFormGroup || control instanceof UntypedFormArray) {
        control.markAsTouched({ onlySelf: true });
        this.validateAllFormFields(control);
      }
    });
  }

  /**
   * Gets the error message for a specific field in a form group.
   * @param formGroup - The FormGroup containing the field.
   * @param fieldName - The name of the field for which to retrieve the error message.
   * @returns The error message as a string.
   */
  getErrorMessage(formGroup: UntypedFormGroup, fieldName: string): string {
    const field = formGroup.get(fieldName) as UntypedFormControl;
    return this.getErrorMessageFromField(field);
  }

  /**
   * Gets the error message for a specific form control.
   * @param field - The FormControl to get the error message from.
   * @param customMessages - Optional custom error messages.
   * @returns The error message as a string.
   */
  getErrorMessageFromField(field: UntypedFormControl, customMessages?: { [key: string]: string }): string {
    if (field?.hasError('required')) {
      return customMessages?.['required'] || 'form.validation.required';
    }
    if (field?.hasError('maxlength')) {
      return customMessages?.['maxlength'] || 'form.validation.maxlength';
    }
    if (field?.hasError('minlength')) {
      return customMessages?.['minlength'] || 'form.validation.minlength';
    }
    if (field?.hasError('min')) {
      return customMessages?.['min'] || 'form.validation.min';
    }
    if (field?.hasError('max')) {
      return customMessages?.['max'] || 'form.validation.max';
    }
    if (field?.hasError('pattern')) {
      return customMessages?.['pattern'] || 'form.validation.pattern';
    }
    if (field?.hasError('aliasTaken')) {
      return customMessages?.['aliasTaken'] || 'form.validation.aliasTaken';
    }
    if (field?.hasError('fieldsMismatch')) {
      return customMessages?.['matchField'] || 'form.validation.fieldsMismatch';
    }
    if (field?.hasError('passwordStrength')) {
      return customMessages?.['passwordStrength'] || 'form.validation.passwordStrength';
    }
    return '';
  }

  /**
   * Extracts translation parameters from validation errors.
   * @param field - The FormControl to extract parameters from.
   * @returns An object with dynamic parameters for translations.
   */
  getErrorMessageParams(field: UntypedFormControl): { [key: string]: any } {
    if (field?.hasError('maxlength') && field.errors) {
      return { requiredLength: field.errors['maxlength']['requiredLength'] };
    }

    if (field?.hasError('minlength') && field.errors) {
      return { requiredLength: field.errors['minlength']['requiredLength'] };
    }

    if (field?.hasError('min') && field.errors) {
      return { requiredValue: field.errors['min']['min'] };
    }

    if (field?.hasError('max') && field.errors) {
      return { requiredValue: field.errors['max']['max'] };
    }

    return {};
  }

  matchFieldsValidator(fieldName: string, matchingFieldName: string): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const field = control.get(fieldName);
      const matchingField = control.get(matchingFieldName);
      return field && matchingField && field.value === matchingField.value ? null : { fieldsMismatch: true };
    };
  }

}
