import {DetailsPageComponent} from "../page/details-page/details-page.component";
import {CardPageComponent} from "../page/card-page/card-page.component";

const PAGE_REGISTRY = new Map<string, any>([
  ['details', DetailsPageComponent],
  ['card', CardPageComponent],
]);

export function getRegisteredPage(type: string) {
  return PAGE_REGISTRY.get(type) || null;
}
