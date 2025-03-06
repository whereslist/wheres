import { CategoryResponse } from "../../categories/model/category-response";
import { AliasResponse } from "src/app/shared/data-access/model/alias";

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
}
