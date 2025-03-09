import { CategoryResponse } from "../../categories/model/category-response";
import { AliasResponse } from "src/app/shared/data-access/model/alias";
import {OpeningHourResponse} from "../../opening-hour/data-access/model/opening-hour-response";

export interface PlaceResponse{
    id: number;
    name: string;
    alias: AliasResponse;
    commercial: boolean;
    mobile: boolean;
    nature: boolean;
    residence: boolean;
    publicSpace: boolean;
    category: CategoryResponse;
    isOpen: boolean;
    openingHoursByDay: Record<number, OpeningHourResponse[]>;
}
