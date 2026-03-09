/** Minimal DTO returned by the /suggest endpoint */
export interface SuggestionResultDto {
  type: string;
  name: string;
  aliasName?: string;
  slug?: string;
  photoUrl?: string;
  contextHint?: string;
}

export interface SuggestionResponseDto {
  results: SuggestionResultDto[];
}
