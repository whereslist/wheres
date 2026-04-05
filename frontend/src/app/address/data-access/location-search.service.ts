import { inject, Injectable } from '@angular/core';
import { Observable, of, forkJoin } from 'rxjs';
import { map, catchError } from 'rxjs/operators';
import { GeocodingService } from '../../geocoding/data-access/geocoding.service';
import { GeocodingSuggestionDto } from '../../geocoding/data-access/model/geocoding-suggestion.dto';
import { LocalStorageService } from '../../shared/data-access/local-storage.service';
import { LocationResult } from './model/location-result';
import { NewAddressDto } from './model/new-address.dto';
import { SearchService } from '../../search/data-access/search.service';

@Injectable({ providedIn: 'root' })
export class LocationSearchService {
  private searchService = inject(SearchService);
  private geocodingService = inject(GeocodingService);
  private localStorageService = inject(LocalStorageService);
  private readonly supportedCountriesAlpha2 = ['br', 'us'];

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

    const places$ = this.searchService.searchPlacesDirect(query).pipe(
      map((response: any) =>
        ((response?.results || []) as any[]).map((place): LocationResult => ({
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

    const countryFilter = countryCodeAlpha2?.toLowerCase() || this.supportedCountriesAlpha2.join(',');
    const regionFilter = regionShortCode?.toLowerCase();
    const geocoding$ = this.geocodingService.forwardGeocoding(
      query,
      countryFilter,
      regionFilter,
      'country,region,postcode,district,place,locality,neighborhood,street,address',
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

    return forkJoin([places$, geocoding$] as const).pipe(
      map(([places, addresses]) => [...places, ...addresses])
    );
  }

  /**
   * Search only registered places (no geocoding addresses).
   * Useful when the UI needs an explicit "inside an existing place" selection.
   */
  searchRegisteredPlaces(query: string): Observable<LocationResult[]> {
    if (!query || query.trim().length < 2) return of([]);

    return this.searchService.searchPlacesDirect(query).pipe(
      map((response: any) =>
        ((response?.results || []) as any[]).map((place): LocationResult => ({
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
    if (!query || query.length < 3) {
      return of([]);
    }
    const countryFilter = countryCodeAlpha2?.toLowerCase() || this.supportedCountriesAlpha2.join(',');
    const regionFilter = regionShortCode?.toLowerCase();
    return this.geocodingService.forwardGeocoding(
      query,
      countryFilter,
      regionFilter,
      'country,region,postcode,district,place,locality,neighborhood,street,address',
      this.getLanguage()
    ).pipe(
      catchError(() => of([]))
    );
  }

  /**
   * Build a NewAddressDto from a geocoding result.
   */
  buildAddressDto(
    geo: any,
    countryCode?: string,
    regionCode?: string,
    displayAddress?: string
  ): NewAddressDto {
    const context = geo.context || {};
    const rawStreetName =
      (geo.featureType === 'street' ? geo.name : undefined)
      || context.street?.name
      || undefined;
    const streetName = rawStreetName?.trim() || undefined;

    const resolvedCountryCode = countryCode
      || context.country?.country_code_alpha_3
      || this.inferCountryCodeFromRegionCode(context.region?.region_code);
    const resolvedRegionCode = regionCode || context.region?.region_code;
    const resolvedDisplayAddress = displayAddress?.trim() || undefined;

    if (!resolvedCountryCode) {
      throw new Error('Country code is required in geocoding result');
    }
    if (geo.latitude == null || geo.longitude == null) {
      throw new Error('Geocoding result must include latitude and longitude');
    }
    if (!geo.fullAddress) {
      throw new Error('Geocoding result must include fullAddress');
    }

    return {
      latitude: geo.latitude,
      longitude: geo.longitude,
      countryCode: resolvedCountryCode,
      regionCode: resolvedRegionCode,
      displayAddress: resolvedDisplayAddress,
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

  private inferCountryCodeFromRegionCode(regionCode?: string): string | undefined {
    if (!regionCode) return undefined;
    const countryAlpha2 = regionCode.split('-')[0]?.trim().toUpperCase();
    if (!countryAlpha2) return undefined;
    if (countryAlpha2 === 'US') return 'USA';
    if (countryAlpha2 === 'BR') return 'BRA';
    return undefined;
  }
}
