import { AddressLine } from "./address-line-request";

export interface AddressRequest {
    id: number;
    number: string;
    unitNumber: string;
    addressLineRequestDTO: AddressLine;
}