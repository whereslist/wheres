import {DetailsPageTemplateComponent} from "../details-page-template/details-page-template.component";
import {AccordionDetailsPageTemplateComponent} from "../accordion-details-page-template/accordion-details-page-template.component";

const PAGE_REGISTRY = new Map<string, any>([
  ['details', DetailsPageTemplateComponent],
  ['accordion', AccordionDetailsPageTemplateComponent],
]);

export function getRegisteredPage(type: string) {
  return PAGE_REGISTRY.get(type) || null;
}
