import { PostalCode } from "./posta-codel-request";

export interface AddressLine {
    id: number;
    name: string;
    districtId: number;
    postalCodeRequestDTO: PostalCode;
}