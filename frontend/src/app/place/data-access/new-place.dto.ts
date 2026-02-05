import {NewAddressDto} from "../../address/data-access/model/new-address.dto";
import {CategoryDto} from "../../category/data-access/model/category.dto";

export interface NewPlaceDto {
  name: string;
  category: CategoryDto;
  address?: NewAddressDto;
  description?: string;
  isCommercial?: boolean;
  isMobile?: boolean;
  isNature?: boolean;
  isResidence?: boolean;
  isPublicSpace?: boolean;
  /** Alias name of parent place (for places inside other places) */
  parentPlaceAliasName?: string;
}
