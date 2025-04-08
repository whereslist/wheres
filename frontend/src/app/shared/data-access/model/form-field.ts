import {ValidatorConfig} from "./validator-config";
import {FieldOption} from "./field-option";
import {Observable} from "rxjs";

export interface FormField {
  name: string;
  type: 'text' | 'date' | 'password' | 'select' | 'autocomplete' | 'checkbox' | 'textarea' | 'radio' | 'photo' | 'opening-hour';
  label: string;
  value?: string;
  appearance?: 'outline' | 'fill';
  validators?: ValidatorConfig[];
  items?: (() => Observable<any>) | any[];
  options?: FieldOption[];
  textPrefix?: string;
  hint?: string;
  icon?: string;
  placeholder?: string;
  defaultValue?: any;
  fetchData?: (() => Observable<any>) | any;
  saveData?: (data: any) => Observable<any>
  onSuccess?: () => void;
  onError?: (error: any) => void;
  fields?: FormField[];
}
