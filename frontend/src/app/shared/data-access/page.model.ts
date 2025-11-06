/**
 * Modelo genérico para resultados paginados da API.
 */
export interface PageModel<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}
