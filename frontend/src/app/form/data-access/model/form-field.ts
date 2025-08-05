import {ValidatorConfig} from "./validator-config";

import {Observable} from "rxjs";

export interface Option {
  value: any;
  label: string;
}

export interface FormField {
  name: string;
  type: 'text' | 'date' | 'password' | 'select' | 'autocomplete' | 'checkbox' | 'textarea' | 'radio' | 'photo';
  label: string;
  value?: string;
  appearance?: 'outline' | 'fill';
  showMessageValidation?: boolean;
  validators?: ValidatorConfig[];
  items?: (() => Observable<any>) | any[];
  options?: Option[];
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
