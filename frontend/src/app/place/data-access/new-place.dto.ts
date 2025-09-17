import { AddressRequest } from "../../address/data-access/model/address-request";

export interface NewPlaceDto {
    name: string;
    description: string;
    address: AddressRequest;
    categoryId: number;
    isCommercial: boolean;
    isMobile: boolean;
    isNature: boolean;
    isResidence: boolean;
    isPublicSpace: boolean;
}
