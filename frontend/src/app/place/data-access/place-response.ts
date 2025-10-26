import {CategoryDto} from "../../category/data-access/model/category.dto";
import {OpeningHourResponse} from "../../opening-hour/data-access/model/opening-hour-response";

export interface PlaceResponse {
  name: string;
  photoUrl?: string;
  aliasName: string;
  description: string;
  category: CategoryDto;
  isOpen: boolean;
  isCommercial: boolean;
  isMobile: boolean;
  isNature: boolean;
  isResidence: boolean;
  isPublicSpace: boolean;
  openingHoursByDay: Record<number, OpeningHourResponse[]>;
}
