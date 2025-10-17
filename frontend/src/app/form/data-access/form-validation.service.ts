import {Injectable} from '@angular/core';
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
        control.markAsTouched({onlySelf: true});
      } else if (control instanceof UntypedFormGroup || control instanceof UntypedFormArray) {
        control.markAsTouched({onlySelf: true});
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
   * @param field - The FormFieldModel for which to retrieve the error message.
   * @param customMessages - Optional custom error messages.
   * @returns The error message as a string.
   */
  getErrorMessageFromField(field: UntypedFormControl, customMessages?: { [key: string]: string }): string {

    if (field?.hasError('required')) {
      return customMessages?.['required'] || 'This field is required.';
    }

    if (field?.hasError('maxlength') && field.errors) {
      const requiredLength = field.errors['maxlength']['requiredLength'];
      return customMessages?.['maxlength'] || `Field cannot be more than ${requiredLength} characters long.`;
    }

    if (field?.hasError('minlength') && field.errors) {
      const requiredLength = field.errors['minlength']['requiredLength'];
      return customMessages?.['minlength'] || `Field cannot be less than ${requiredLength} characters long.`;
    }

    if (field?.hasError('min') && field.errors) {
      const requiredValue = field.errors['min']['min'];
      return customMessages?.['min'] || `Minimum value is ${requiredValue}.`;
    }

    if (field?.hasError('max') && field.errors) {
      const requiredValue = field.errors['max']['max'];
      return customMessages?.['max'] || `Maximum value is ${requiredValue}.`;
    }

    if (field?.hasError('pattern') && field.errors) {
      return customMessages?.['pattern'] || 'Invalid format.';
    }

    if (field?.hasError('aliasTaken')) {
      return customMessages?.['aliasTaken'] || 'Este apelido já está em uso.';
    }

    if (field?.hasError('fieldsMismatch') && field.errors) {
      return customMessages?.['matchField'] || 'The fields do not match.';
    }

    if (field?.hasError('passwordStrength') && field.errors) {
      return customMessages?.['passwordStrength'] || 'Weak password.';
    }

    return field['errors'] ? 'Error' : '';

  }

  matchFieldsValidator(fieldName: string, matchingFieldName: string): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const field = control.get(fieldName);
      const matchingField = control.get(matchingFieldName);
      return field && matchingField && field.value === matchingField.value ? null : {fieldsMismatch: true};
    };
  }

}
