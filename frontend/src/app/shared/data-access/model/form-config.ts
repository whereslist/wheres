import {FormField} from "./form-field";
import {Observable} from "rxjs";

export interface FormConfig {
  fields: FormField[];
  saveData: (data: any) => Observable<any>;
  fetchData?: (() => Observable<any>) | any;
}
