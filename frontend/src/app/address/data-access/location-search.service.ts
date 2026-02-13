import { inject, Injectable } from '@angular/core';
import { Observable, of, forkJoin } from 'rxjs';
import { map, catchError } from 'rxjs/operators';
import { SearchService } from '../../search/data-access/search.service';
import { GeocodingService } from '../../geocoding/data-access/geocoding.service';
import { GeocodingSuggestionDto } from '../../geocoding/data-access/model/geocoding-suggestion.dto';
import { LocalStorageService } from '../../shared/data-access/local-storage.service';
import { LocationResult } from './model/location-result';
import { NewAddressDto } from './model/new-address.dto';

@Injectable({ providedIn: 'root' })
export class LocationSearchService {
  private searchService = inject(SearchService);
  private geocodingService = inject(GeocodingService);
  private localStorageService = inject(LocalStorageService);

  /**
   * Unified search: places (Elasticsearch) + geocoded addresses.
   * Used by events and create-place where the user can pick an existing place or a new address.
   */
  searchUnified(
    query: string,
    countryCodeAlpha2?: string,
    regionShortCode?: string
  ): Observable<LocationResult[]> {
    if (!query || query.trim().length < 2) return of([]);

    const places$ = this.searchService.searchPlaces(query, 0).pipe(
      map(response =>
        (response.results || []).map((place: any): LocationResult => ({
          fullAddress: place.address
            ? `${place.name} - ${place.address}`
            : place.name,
          displaySecondary: place.address || '',
          isPlace: true,
          placeAliasName: place.aliasName
        }))
      ),
      catchError(() => of([]))
    );

    let geocoding$: Observable<LocationResult[]> = of([]);
    if (countryCodeAlpha2 && regionShortCode) {
      geocoding$ = this.geocodingService.forwardGeocoding(
        query,
        countryCodeAlpha2.toLowerCase(),
        regionShortCode.toLowerCase(),
        'street',
        this.getLanguage()
      ).pipe(
        map(addresses => addresses.map((addr: any): LocationResult => ({
          fullAddress: addr.fullAddress,
          displaySecondary: '',
          isPlace: false,
          geocodingData: addr,
          latitude: addr.latitude,
          longitude: addr.longitude
        }))),
        catchError(() => of([]))
      );
    }

    return forkJoin([places$, geocoding$]).pipe(
      map(([places, addresses]) => [...places, ...addresses])
    );
  }

  /**
   * Geocoding-only search: only forward geocoding, no place search.
   * Used by places where the user only picks an address.
   */
  searchGeocodingOnly(
    query: string,
    countryCodeAlpha2?: string,
    regionShortCode?: string
  ): Observable<GeocodingSuggestionDto[]> {
    if (!query || query.length < 3 || !countryCodeAlpha2 || !regionShortCode) {
      return of([]);
    }
    return this.geocodingService.forwardGeocoding(
      query,
      countryCodeAlpha2.toLowerCase(),
      regionShortCode.toLowerCase(),
      'street',
      this.getLanguage()
    ).pipe(
      catchError(() => of([]))
    );
  }

  /**
   * Build a NewAddressDto from a geocoding result.
   */
  buildAddressDto(geo: any, countryCode: string, regionCode?: string): NewAddressDto {
    const context = geo.context || {};
    let streetName = '';
    if (geo.featureType === 'street') {
      streetName = geo.name;
    }

    return {
      latitude: geo.latitude,
      longitude: geo.longitude,
      countryCode,
      regionCode,
      formattedAddress: geo.fullAddress,
      streetName,
      postalCode: context.postcode?.name,
      districtName: context.district?.name,
      cityName: context.place?.name,
      localityName: context.locality?.name,
      neighborhoodName: context.neighborhood?.name
    };
  }

  getLanguage(): string | undefined {
    const wsLang = this.localStorageService.getItem('ws_lang');
    if (!wsLang) return undefined;
    return wsLang.split('-')[0];
  }
}
