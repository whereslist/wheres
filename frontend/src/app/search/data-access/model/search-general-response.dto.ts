import { GeneralResponseDto } from "./general-response.dto";

export interface SearchGeneralResponseDto {
  results: GeneralResponseDto[];
  totalHits: number;
  featured?: boolean;
}
