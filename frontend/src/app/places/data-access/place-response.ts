import {CategoryResponse} from "../../categories/model/category-response";
import {OpeningHourResponse} from "../../opening-hour/data-access/model/opening-hour-response";

export interface PlaceResponse {
  name: string;
  photoUrl?: string;
  aliasName: string;
  description: string;
  category: CategoryResponse;
  isOpen: boolean;
  isCommercial: boolean;
  isMobile: boolean;
  isNature: boolean;
  isResidence: boolean;
  isPublicSpace: boolean;
  openingHoursByDay: Record<number, OpeningHourResponse[]>;
}
