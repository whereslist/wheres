import {FormField} from "./form-field";
import {Observable} from "rxjs";

export interface FormConfig {
  type: 'simple-form' | 'accordion-form';
  fields: FormField[];
  fetchData?: (() => Observable<any>) | any;
  saveData?: (data: any) => Observable<any>;
  onSuccess?: () => void;
  onError?: (error: any) => void;
}
