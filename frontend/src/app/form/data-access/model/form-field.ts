import {ValidatorConfig} from "./validator-config";

import {Observable} from "rxjs";
import {AsyncValidatorConfig} from "./async-validator-config";

export interface StaticDataSource {
  type: 'static';
  data: any[];
}

export interface RemoteDataSource {
  type: 'remote';
  load: () => Observable<any[]>;
}

export interface SearchDataSource {
  type: 'search';
  search: (query: string) => Observable<any[]>;
}

export type FieldDataSource = StaticDataSource | RemoteDataSource | SearchDataSource;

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
  containerClass?: string;
  row?: string;
  hideLabel?: boolean;
  hideMessageValidation?: boolean;
  validators?: ValidatorConfig[];
  asyncValidators?: AsyncValidatorConfig[];
  dataSource?: FieldDataSource;
  trackBy?: string;
  displayBy?: string;
  options?: Option[];
  textPrefix?: string;
  hintTop?: string;
  hintText?: string;
  hintNumber?: number;
  iconPrefix?: string;
  iconSuffix?: string;
  placeholder?: string;
  defaultValue?: any;
  fields?: FormField[];
}
