import { AddressLineRequest } from "./address-line-request";

export interface AddressRequest {
    number: string;
    unitNumber: string;
    addressLineRequestDTO: AddressLineRequest;
}