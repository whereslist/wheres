import { PostalCodeRequest } from "./posta-codel-request";

export interface AddressLineRequest {
    id: number;
    name: string;
    districtId: number;
    postalCodeRequestDTO: PostalCodeRequest;
}