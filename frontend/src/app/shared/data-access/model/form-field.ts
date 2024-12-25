import {ValidatorConfig} from "./validator-config";
import {FieldOption} from "./field-option";

export interface FormField{
  name: string;
  type: 'text' | 'select' | 'checkbox' | 'textarea' | 'radio';
  label: string;
  validators?: ValidatorConfig[];
  options?: FieldOption[];
  icon?: string;
  placeholder?: string;
  defaultValue?: any;
}
