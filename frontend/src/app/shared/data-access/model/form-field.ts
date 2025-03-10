import {ValidatorConfig} from "./validator-config";
import {FieldOption} from "./field-option";
import {Observable} from "rxjs";
import {FieldSelected} from "./field.item";

export interface FormField{
  name: string;
  type: 'text' | 'select' | 'autocomplete' | 'checkbox' | 'textarea' | 'radio';
  label: string;
  validators?: ValidatorConfig[];
  items?: () => Observable<any>;
  options?: FieldOption[];
  icon?: string;
  placeholder?: string;
  defaultValue?: any;
}
