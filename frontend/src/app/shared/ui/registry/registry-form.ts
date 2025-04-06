import {SimpleFormComponent} from "../form-style/simple-form/simple-form.component";
import {AccordionFormComponent} from "../form-style/accordion-form/accordion-form.component";

const FORM_REGISTRY = new Map<string, any>([
  ['simple-form', SimpleFormComponent],
  ['accordion-form', AccordionFormComponent],
]);

export function getRegisteredForm(type: string) {
  return FORM_REGISTRY.get(type) || null;
}
