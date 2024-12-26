import {FormField} from "./form-field";
import {PageConfig} from "./page-config";

export interface FormConfig {
  page: PageConfig;
  fields: FormField[];
}
