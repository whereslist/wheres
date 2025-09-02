import {ValidatorConfig} from "./validator-config";

import {Observable} from "rxjs";
import {AsyncValidatorConfig} from "./async-validator-config";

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
  hideLabel?: boolean;
  hideMessageValidation?: boolean;
  validators?: ValidatorConfig[];
  asyncValidators?: AsyncValidatorConfig[];
  items?: (() => Observable<any>) | any[];
  options?: Option[];
  textPrefix?: string;
  hintTop?: string;
  hintText?: string;
  hintNumber?: number;
  icon?: string;
  placeholder?: string;
  defaultValue?: any;
  fields?: FormField[];
}
