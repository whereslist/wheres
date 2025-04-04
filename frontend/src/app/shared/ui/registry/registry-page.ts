import {DetailsPageComponent} from "../page/details-page/details-page.component";
import {AccordionPageComponent} from "../page/accordion-page/accordion-page.component";

const PAGE_REGISTRY = new Map<string, any>([
  ['form', DetailsPageComponent],
  ['accordion', AccordionPageComponent],
]);

export function getRegisteredPage(type: string) {
  return PAGE_REGISTRY.get(type) || null;
}
