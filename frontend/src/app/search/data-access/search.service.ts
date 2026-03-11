import { Injectable } from '@angular/core';
import { Observable } from "rxjs";
import { HttpClient, HttpParams } from "@angular/common/http";
import { environment } from "../../../environments/environment";
import { SearchGeneralResponseDto } from "./model/search-general-response.dto";
import { EntityType } from "./model/general-response.dto";
import { SearchFilter } from "./model/search-filter.model";
import { SuggestionResponseDto } from "./model/suggestion-result.dto";

@Injectable({
  providedIn: 'root'
})
export class SearchService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  /**
   * Fast suggestion search for autocomplete dropdowns.
   * Calls the dedicated /suggest endpoint returning minimal fields + contextHint.
   */
  suggestSearch(query: string, lat?: number, lon?: number): Observable<SuggestionResponseDto> {
    let params = new HttpParams().set('q', query);
    if (lat !== undefined) params = params.set('lat', lat.toString());
    if (lon !== undefined) params = params.set('lon', lon.toString());
    return this.httpClient.get<SuggestionResponseDto>(`${this.url}/public/search/suggest`, { params });
  }

  /**
   * General search across all entity types.
   * Used by search input autocomplete and general search page.
   * @param partialString - Search query string
   * @param page - Page number for pagination (0-indexed)
   */
  autoSuggestionSearch(partialString: string, page: number): Observable<SearchGeneralResponseDto> {
    const params = new HttpParams()
      .set('q', partialString)
      .set('p', page);

    return this.httpClient.get<SearchGeneralResponseDto>(`${this.url}/public/search`, { params });
  }

  /**
   * Search with filters and entity type
   */
  searchWithFilters(filter: SearchFilter, page: number): Observable<SearchGeneralResponseDto> {
    let params = new HttpParams().set('p', page);

    if (filter.query) {
      params = params.set('q', filter.query);
    }
    if (filter.entityType) {
      params = params.set('type', filter.entityType);
    }
    if (filter.category) {
      params = params.set('category', filter.category);
    }
    if (filter.location) {
      params = params.set('location', filter.location);
    }
    if (filter.isOpen !== undefined) {
      params = params.set('isOpen', filter.isOpen.toString());
    }
    if (filter.minRating !== undefined) {
      params = params.set('minRating', filter.minRating.toString());
    }
    if (filter.priceRange) {
      params = params.set('priceRange', filter.priceRange);
    }
    if (filter.isCommercial !== undefined) {
      params = params.set('isCommercial', filter.isCommercial.toString());
    }
    if (filter.isNature !== undefined) {
      params = params.set('isNature', filter.isNature.toString());
    }
    if (filter.isPublicSpace !== undefined) {
      params = params.set('isPublicSpace', filter.isPublicSpace.toString());
    }
    if (filter.sortBy) {
      params = params.set('sortBy', filter.sortBy);
    }
    if (filter.productType) {
      params = params.set('productType', filter.productType);
    }
    if (filter.condition) {
      params = params.set('condition', filter.condition);
    }
    if (filter.minPrice !== undefined) {
      params = params.set('minPrice', filter.minPrice.toString());
    }
    if (filter.maxPrice !== undefined) {
      params = params.set('maxPrice', filter.maxPrice.toString());
    }
    if (filter.currency) {
      params = params.set('currency', filter.currency);
    }
    if (filter.dateFrom) {
      params = params.set('dateFrom', filter.dateFrom.toISOString().substring(0, 10));
    }
    if (filter.dateTo) {
      params = params.set('dateTo', filter.dateTo.toISOString().substring(0, 10));
    }
    if (filter.eventType) {
      params = params.set('eventType', filter.eventType);
    }
    if (filter.timeFilter) {
      params = params.set('timeFilter', filter.timeFilter);
    }
    if (filter.serviceMode) {
      params = params.set('serviceMode', filter.serviceMode);
    }
    if (filter.announcementType) {
      params = params.set('announcementType', filter.announcementType);
    }
    if (filter.lat !== undefined) {
      params = params.set('lat', filter.lat.toString());
    }
    if (filter.lon !== undefined) {
      params = params.set('lon', filter.lon.toString());
    }
    if (filter.radiusKm !== undefined) {
      params = params.set('radiusKm', filter.radiusKm.toString());
    }

    return this.httpClient.get<SearchGeneralResponseDto>(`${this.url}/public/search`, { params });
  }

  /**
   * Search for places only with optional filters
   */
  searchPlaces(
    query: string,
    page: number,
    category?: string,
    isOpen?: boolean,
    minRating?: number,
    priceRange?: string
  ): Observable<SearchGeneralResponseDto> {
    let params = new HttpParams()
      .set('q', query)
      .set('p', page)
      .set('type', 'place');

    if (category) {
      params = params.set('category', category);
    }

    if (isOpen !== undefined) {
      params = params.set('isOpen', isOpen.toString());
    }

    if (minRating !== undefined) {
      params = params.set('minRating', minRating.toString());
    }

    if (priceRange) {
      params = params.set('priceRange', priceRange);
    }

    return this.httpClient.get<SearchGeneralResponseDto>(`${this.url}/public/search`, { params });
  }

  /**
   * Busca apenas places usando a rota dedicada /public/search/places
   */
  searchPlacesDirect(query: string, page: number = 0): Observable<any> {
    let params = new HttpParams().set('q', query).set('p', page);
    return this.httpClient.get<any>(`${this.url}/public/search/places`, { params });
  }

  /**
   * Busca apenas events usando a rota dedicada /public/search/events
   */
  searchEventsDirect(query: string, page: number = 0): Observable<any> {
    let params = new HttpParams().set('q', query).set('p', page);
    return this.httpClient.get<any>(`${this.url}/public/search/events`, { params });
  }

  /**
   * Search for events only with optional event-specific filters
   */
  searchEvents(query: string, page: number, filter?: SearchFilter): Observable<SearchGeneralResponseDto> {
    let params = new HttpParams()
      .set('q', query)
      .set('p', page)
      .set('type', 'event');

    if (filter?.eventType) {
      params = params.set('eventType', filter.eventType);
    }
    if (filter?.timeFilter) {
      params = params.set('timeFilter', filter.timeFilter);
    }
    if (filter?.dateFrom) {
      params = params.set('dateFrom', filter.dateFrom.toISOString().substring(0, 10));
    }
    if (filter?.dateTo) {
      params = params.set('dateTo', filter.dateTo.toISOString().substring(0, 10));
    }

    return this.httpClient.get<SearchGeneralResponseDto>(`${this.url}/public/search`, { params });
  }

  /**
   * Search for persons only
   */
  searchPersons(query: string, page: number): Observable<SearchGeneralResponseDto> {
    const params = new HttpParams()
      .set('q', query)
      .set('p', page)
      .set('type', 'person');

    return this.httpClient.get<SearchGeneralResponseDto>(`${this.url}/public/search`, { params });
  }

}
