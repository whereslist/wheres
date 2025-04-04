import {FormField} from "./form-field";
import {Observable} from "rxjs";

export interface FormConfig {
  type: 'form' | 'accordion';
  fields: FormField[];
  fetchData?: (() => Observable<any>) | any;
  saveData?: (data: any) => Observable<any>;
}
