import { PostalCode } from "./posta-codel";

export interface AddressLine {
    id: number;
    name: string;
    districtId: number;
    postalCodeRequestDTO: PostalCode;
}