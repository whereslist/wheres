import { AddressLine } from "./address-line";

export interface Address {
    id: number;
    number: string;
    unitNumber: string;
    addressLineRequestDTO: AddressLine;
}