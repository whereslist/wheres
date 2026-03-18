import { inject, Injectable } from "@angular/core";
import {
  AbstractControl,
  AsyncValidatorFn,
  FormBuilder,
  FormGroup,
  ValidationErrors,
  ValidatorFn,
  Validators
} from "@angular/forms";
import { FormFieldModel } from "./model/form-field.model";
import { ValidatorConfigModel } from "./model/validator-config.model";
import { CustomValidators } from "./custom-validators";
import { AliasService } from "../../alias/data-access/alias.service";
import { AsyncValidatorConfigModel } from "./model/async-validator-config.model";
import { catchError, map, Observable, of, switchMap, timer } from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class FormFactoryService {

  private aliasService = inject(AliasService);

  constructor(private formBuilder: FormBuilder) {
  }

  public createForm(fields: FormFieldModel | FormFieldModel[]): FormGroup {

    if (!Array.isArray(fields)) {
      fields = [fields];
    }

    const controls = fields.reduce((acc, field) => {
      // Support composite 'money' field: create two controls (price and currency)
      if (field.type === 'money') {
        const priceName = field.priceControlName || `${field.name}Price`;
        const currencyName = field.currencyControlName || `${field.name}Currency`;
        acc[priceName] = [
          { value: field.defaultValue?.price || '', disabled: field.disabled || false },
          this.mapValidators(field.validators || []),
          this.mapAsyncValidators(field.asyncValidators || [])
        ];
        acc[currencyName] = [
          { value: field.defaultValue?.currency || '', disabled: field.disabled || false },
          this.mapValidators(field.validators || []),
          this.mapAsyncValidators(field.asyncValidators || [])
        ];
      } else if (field.type === 'checkbox' && field.fields) {
        field.fields.forEach(subField => {
          acc[subField.name] = [
            subField.defaultValue || '',
            this.mapValidators(subField.validators || [])
          ];
        });
      } else if (field.type === 'chip-list') {
        acc[field.name] = [
          { value: field.defaultValue ?? [], disabled: field.disabled || false },
          this.mapValidators(field.validators || []),
          this.mapAsyncValidators(field.asyncValidators || [])
        ];
      } else {
        acc[field.name] = [
          { value: field.defaultValue || '', disabled: field.disabled || false },
          this.mapValidators(field.validators || []),
          this.mapAsyncValidators(field.asyncValidators || [])
        ];
      }
      return acc;
    }, {} as { [key: string]: any });

    return this.formBuilder.group(controls);
  }

  private mapValidators(validatorConfigs: ValidatorConfigModel[]): ValidatorFn[] {
    return validatorConfigs.map(config => {
      switch (config.type) {
        case 'required':
          return Validators.required;
        case 'requiredTrue':
          return Validators.requiredTrue;
        case 'minLength':
          return Validators.minLength(config.value);
        case 'maxLength':
          return Validators.maxLength(config.value);
        case 'pattern':
          return Validators.pattern(config.value);
        case 'email':
          return Validators.email;
        case 'matchField':
          return CustomValidators.matchFields(config.matchWith!);
        case 'passwordStrength':
          return CustomValidators.passwordStrength();
        case 'min':
          return Validators.min(config.value);
        case 'max':
          return Validators.max(config.value);
        default:
          throw new Error(`Validator type "${config.type}" is not supported.`);
      }
    });
  }

  private mapAsyncValidators(asyncValidatorConfigs: AsyncValidatorConfigModel[]): AsyncValidatorFn[] {
    return asyncValidatorConfigs.map(config => {
      switch (config.type) {
        case 'aliasAvailable':
          return this.aliasAvailableValidator();
        default:
          throw new Error(`Async validator type "${config.type}" is not supported.`);
      }
    });
  }

  private aliasAvailableValidator(): AsyncValidatorFn {
    return (control: AbstractControl): Observable<ValidationErrors | null> => {
      if (!control.value) {
        return of(null);
      }
      return timer(500).pipe(
        switchMap(() =>
          this.aliasService.checkAvailability(control.value).pipe(
            map(response => (response.available ? null : { aliasTaken: true })),
            catchError(() => of(null))
          )
        )
      );
    };
  }

}
