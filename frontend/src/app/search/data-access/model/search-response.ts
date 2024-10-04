import {DocumentResponse} from "./document-response";

export interface SearchResponse {
  results: DocumentResponse[];
  totalHits: number;
}
