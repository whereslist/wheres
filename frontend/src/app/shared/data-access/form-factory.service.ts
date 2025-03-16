import {Injectable} from "@angular/core";
import {FormBuilder, FormGroup, ValidatorFn, Validators} from "@angular/forms";
import {FormField} from "./model/form-field";
import {ValidatorConfig} from "./model/validator-config";
import {CustomValidators} from "./custom-validators";
import {map, Observable, of} from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class FormFactoryService {
  constructor(private formBuilder: FormBuilder) {
  }

  public createForm(fields: FormField | FormField[]): FormGroup {

    if (!Array.isArray(fields)) {
      fields = [fields];
    }

    const controls = fields.reduce((acc, field) => {
      acc[field.name] = [
        field.defaultValue || '',
        this.mapValidators(field.validators || [])
      ];
      return acc;
    }, {} as { [key: string]: any });

    return this.formBuilder.group(controls);
  }

  public createFetchObservables(fields: FormField | FormField[]): Observable<{ [key: string]: any }>[] {
    return (Array.isArray(fields) ? fields : [fields]).map(field => {
      if (field.fetchData) {
        if (typeof field.fetchData === 'function') {
          return field.fetchData().pipe(map(data => ({[field.name]: data})));
        } else {
          return of({[field.name]: field.fetchData});
        }
      }
      return of({});
    });
  }

  public createSaveObservables(fields: FormField | FormField[], currentValue: any): Observable<any>[] {
    return (Array.isArray(fields) ? fields : [fields]).map(field => {
      if (field.saveData) {
        return field.saveData(currentValue[field.name]);
      }
      return of(null);
    });
  }

  private mapValidators(validatorConfigs: ValidatorConfig[]): ValidatorFn[] {
    return validatorConfigs.map(config => {
      switch (config.type) {
        case 'required':
          return Validators.required;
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
        default:
          throw new Error(`Validator type "${config.type}" is not supported.`);
      }
    });
  }

}
