import {AbstractControl, ValidationErrors, ValidatorFn} from '@angular/forms';
import {Subscription, takeWhile} from 'rxjs';

export class CustomValidators {

  static matchFields(matchingFieldName: string): ValidatorFn {
    let subscription: Subscription;

    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.parent) return null;
      const matchingControl = control.parent.get(matchingFieldName);
      if (!matchingControl) return null;

      if (subscription) {
        subscription.unsubscribe();
      }

      subscription = matchingControl.valueChanges
        .pipe(takeWhile(() => !!control.parent))
        .subscribe(() => {
          control.updateValueAndValidity({emitEvent: false});
        });

      return control.value === matchingControl.value
        ? null
        : {fieldsMismatch: true};
    };
  }

  static passwordStrength(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const value = control.value;
      if (!value) return null;

      const hasUpperCase = /[A-Z]/.test(value);
      const hasLowerCase = /[a-z]/.test(value);
      const hasNumber = /[0-9]/.test(value);
      const hasSpecialChar = /[!@#$%^&*]/.test(value);

      const valid = hasUpperCase && hasLowerCase && hasNumber && hasSpecialChar;

      return valid ? null : {
        passwordStrength: {
          hasUpperCase,
          hasLowerCase,
          hasNumber,
          hasSpecialChar
        }
      };
    };
  }

}
