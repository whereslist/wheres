import {Injectable} from "@angular/core";
import {FormBuilder, FormGroup} from "@angular/forms";
import {FormField} from "./model/form-field";

@Injectable({providedIn: 'root'})
export class FormFactoryService {

  constructor(private formBuilder: FormBuilder) {
  }

  createForm(fields: FormField[]): FormGroup {
    const controls = fields.reduce((acc, field) => {
      acc[field.name] = [field.defaultValue || '', field.validators || []];
      return acc;
    }, {} as { [key: string]: any });

    return this.formBuilder.group(controls);
  }
}
