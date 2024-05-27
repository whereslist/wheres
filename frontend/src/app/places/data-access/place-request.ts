import { AddressRequest } from "src/app/addresses/data-access/model/address-request";

export interface PlaceRequest {
    agrees: boolean;
    placeAlias: string;
    name: string;
    address: AddressRequest;
    countryCode: string;
    phoneNumber: string;
    categoryId: number;
    openingHours: [],
    closedDays: [],
    isCommercial: boolean;
    isMobile: boolean;
    isNature: boolean;
    isResidence: boolean;
    isPublicSpace: boolean;
}