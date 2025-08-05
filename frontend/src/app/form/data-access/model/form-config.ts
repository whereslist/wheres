import {FormField} from "./form-field";
import {Observable} from "rxjs";

export interface FormConfig {
  fields: FormField[];
  fetchData?: (() => Observable<any>) | any;
  saveData?: (data: any) => Observable<any>;
  onSuccess?: () => void;
  onErrorMessage?: string;
}
