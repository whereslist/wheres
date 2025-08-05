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
      if (field.type === 'checkbox' && field.fields) {
        field.fields.forEach(subField => {
          acc[subField.name] = [
            subField.defaultValue || '',
            this.mapValidators(subField.validators || [])
          ];
        });
      } else {
        acc[field.name] = [
          field.defaultValue || '',
          this.mapValidators(field.validators || [])
        ];
      }
      return acc;
    }, {} as { [key: string]: any });

    return this.formBuilder.group(controls);
  }

  public createFetchObservables(fields: FormField | FormField[]): Observable<{ [key: string]: any }>[] {
    const observables: Observable<{ [key: string]: any }>[] = [];

    (Array.isArray(fields) ? fields : [fields]).forEach(field => {
      if (field.fetchData) {
        if (typeof field.fetchData === 'function') {
          observables.push(field.fetchData().pipe(map(data => ({[field.name]: data}))));
        } else {
          observables.push(of({[field.name]: field.fetchData}));
        }
      }

      if (field.fields) {
        observables.push(...this.createFetchObservables(field.fields));
      }
    });

    return observables;
  }

  public createSaveObservables(fields: FormField | FormField[], currentValue: any): Observable<any>[] {
    const observables: Observable<any>[] = [];

    (Array.isArray(fields) ? fields : [fields]).forEach(field => {
      if (field.saveData) {
        let value = currentValue[field.name];
        if (field.fields) {
          value = field.fields.reduce((acc: { [key: string]: any }, subField) => {
            acc[subField.name] = currentValue[subField.name];
            return acc;
          }, {});
        }
        if (currentValue instanceof FormData) {
          value = currentValue;
        }
        observables.push(field.saveData(value));
      }

      if (field.fields) {
        observables.push(...this.createSaveObservables(field.fields, currentValue));
      }
    });

    return observables;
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
