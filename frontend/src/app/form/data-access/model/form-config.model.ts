import {FormFieldModel} from "./form-field.model";
import {Observable} from "rxjs";

export interface FormConfigModel {
  fields: FormFieldModel[];
  fetchData?: (() => Observable<any>) | any;
}
