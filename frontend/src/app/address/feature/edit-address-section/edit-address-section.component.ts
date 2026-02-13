import { Component, inject, Input, OnInit } from '@angular/core';
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AsyncPipe } from '@angular/common';
import { Observable, of, Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap, startWith, map } from 'rxjs/operators';
import { CountryService } from '../../../country/data-access/country.service';
import { RegionService } from '../../../region/data-access/region.service';
import { CountryResponseDto } from '../../../country/data-access/model/country-response.dto';
import { RegionResponseDto } from '../../../region/data-access/model/region-response.dto';
import { GeocodingSuggestionDto } from '../../../geocoding/data-access/model/geocoding-suggestion.dto';
import { LocationResult } from '../../data-access/model/location-result';
import { LocationSearchService } from '../../data-access/location-search.service';
import { TranslateModule, TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-edit-address-section',
  imports: [
    ReactiveFormsModule,
    MatIconModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatAutocompleteModule,
    AsyncPipe,
    TranslateModule
  ],
  templateUrl: './edit-address-section.component.html',
  styleUrl: './edit-address-section.component.css'
})
export class EditAddressSectionComponent implements OnInit {
  @Input() searchMode: 'unified' | 'geocoding-only' = 'geocoding-only';
  @Input() existingAddress?: any;
  @Input() existingPlaceName?: string | null;
  @Input() existingAddressFormatted?: string | null;
  @Input() saveAddress!: (dto: any) => Observable<any>;

  private fb = inject(FormBuilder);
  private countryService = inject(CountryService);
  private regionService = inject(RegionService);
  private locationSearchService = inject(LocationSearchService);
  private snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);

  addressForm!: FormGroup;
  isSaving = false;

  countries$: Observable<CountryResponseDto[]> = of([]);
  filteredCountries$: Observable<CountryResponseDto[]> = of([]);
  regions$: Observable<RegionResponseDto[]> = of([]);
  filteredRegions$: Observable<RegionResponseDto[]> = of([]);
  suggestions$: Observable<(LocationResult | GeocodingSuggestionDto)[]> = of([]);

  private searchSubject = new Subject<string>();
  selectedCountry: CountryResponseDto | null = null;
  selectedRegion: RegionResponseDto | null = null;
  selectedResult: LocationResult | GeocodingSuggestionDto | null = null;

  get countryControl(): FormControl {
    return this.addressForm.get('country') as FormControl;
  }
  get regionControl(): FormControl {
    return this.addressForm.get('region') as FormControl;
  }
  get locationControl(): FormControl {
    return this.addressForm.get('location') as FormControl;
  }

  ngOnInit(): void {
    this.addressForm = this.fb.group({
      country: [''],
      region: [{ value: '', disabled: true }],
      location: [{ value: '', disabled: true }]
    });

    this.addressForm.get('country')!.valueChanges.subscribe(value => {
      if (value && typeof value === 'object' && value.countryCode) {
        this.selectedCountry = value;
      }
    });

    this.addressForm.get('region')!.valueChanges.subscribe(value => {
      if (value && typeof value === 'object' && value.regionShortCode) {
        this.selectedRegion = value;
      }
    });

    this.loadCountriesAndPrefill();
    this.setupSearch();
  }

  private loadCountriesAndPrefill(): void {
    this.countries$ = this.countryService.list();
    this.filteredCountries$ = this.addressForm.get('country')!.valueChanges.pipe(
      startWith(''),
      switchMap(value => {
        const filterValue = typeof value === 'string' ? value.toLowerCase() : '';
        return this.countries$.pipe(
          map(countries => countries.filter(c =>
            c.name.toLowerCase().includes(filterValue)
          ))
        );
      })
    );

    if (this.existingAddress?.country) {
      this.countryService.list().subscribe(countries => {
        const existingCountryCode = this.existingAddress?.country?.countryCode;
        const matchingCountry = countries.find(c => c.countryCode === existingCountryCode);
        if (matchingCountry) {
          this.selectedCountry = matchingCountry;
          this.addressForm.get('country')!.setValue(matchingCountry);

          this.addressForm.get('region')!.enable();
          this.regions$ = this.regionService.listByCountry(matchingCountry.countryCode);
          this.filteredRegions$ = this.addressForm.get('region')!.valueChanges.pipe(
            startWith(''),
            switchMap(value => {
              const filterValue = typeof value === 'string' ? value.toLowerCase() : '';
              return this.regions$.pipe(
                map(regions => regions.filter(r =>
                  r.name.toLowerCase().includes(filterValue)
                ))
              );
            })
          );

          if (this.existingAddress?.region) {
            this.regionService.listByCountry(matchingCountry.countryCode).subscribe(regions => {
              const existingRegionCode = this.existingAddress?.region?.regionShortCode;
              const matchingRegion = regions.find(r => r.regionShortCode === existingRegionCode);
              if (matchingRegion) {
                this.selectedRegion = matchingRegion;
                this.addressForm.get('region')!.setValue(matchingRegion);
                this.addressForm.get('location')!.enable();

                if (this.existingPlaceName) {
                  this.addressForm.get('location')!.setValue(this.existingPlaceName);
                } else if (this.existingAddressFormatted) {
                  this.addressForm.get('location')!.setValue(this.existingAddressFormatted);
                }
              }
            });
          }
        }
      });
    }
  }

  private setupSearch(): void {
    this.suggestions$ = this.searchSubject.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      switchMap(query => {
        if (!query || query.length < 2) return of([]);
        const countryCode = this.selectedCountry?.countryCodeAlpha2;
        const regionCode = this.selectedRegion?.regionShortCode;
        return this.searchMode === 'unified'
          ? this.locationSearchService.searchUnified(query, countryCode, regionCode)
          : this.locationSearchService.searchGeocodingOnly(query, countryCode, regionCode);
      })
    );
  }

  onCountrySelected(country: CountryResponseDto): void {
    this.selectedCountry = country;
    this.selectedRegion = null;
    this.selectedResult = null;

    this.addressForm.get('region')!.enable();
    this.addressForm.get('region')!.setValue('');
    this.addressForm.get('location')!.disable();
    this.addressForm.get('location')!.setValue('');

    this.regions$ = this.regionService.listByCountry(country.countryCode);
    this.filteredRegions$ = this.addressForm.get('region')!.valueChanges.pipe(
      startWith(''),
      switchMap(value => {
        const filterValue = typeof value === 'string' ? value.toLowerCase() : '';
        return this.regions$.pipe(
          map(regions => regions.filter(r =>
            r.name.toLowerCase().includes(filterValue)
          ))
        );
      })
    );
  }

  onRegionSelected(region: RegionResponseDto): void {
    this.selectedRegion = region;
    this.selectedResult = null;
    this.addressForm.get('location')!.enable();
    this.addressForm.get('location')!.setValue('');
  }

  onLocationInput(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.searchSubject.next(value);
  }

  onLocationSelected(result: any): void {
    this.selectedResult = result;
  }

  displayCountry(country: CountryResponseDto): string {
    return country ? country.name : '';
  }

  displayRegion(region: RegionResponseDto): string {
    return region ? region.name : '';
  }

  displayLocation(value: any): string {
    if (!value) return '';
    if (typeof value === 'string') return value;
    return value.fullAddress || value.displayName || '';
  }

  isLocationResult(item: any): item is LocationResult {
    return item && 'isPlace' in item;
  }

  save(): void {
    if (!this.selectedResult) {
      this.snackBar.open(
        this.translate.instant('editAddress.selectLocation'),
        this.translate.instant('form.close'),
        { duration: 3000 }
      );
      return;
    }

    this.isSaving = true;
    let dto: any;

    if (this.isLocationResult(this.selectedResult) && this.selectedResult.isPlace) {
      dto = { placeAliasName: this.selectedResult.placeAliasName };
    } else {
      const geo = this.isLocationResult(this.selectedResult)
        ? this.selectedResult.geocodingData
        : this.selectedResult;

      if (!geo || !this.selectedCountry) {
        this.isSaving = false;
        return;
      }

      const addressPayload = this.locationSearchService.buildAddressDto(
        geo,
        this.selectedCountry.countryCode,
        this.selectedRegion?.regionCode
      );

      dto = this.searchMode === 'unified'
        ? { address: addressPayload }
        : addressPayload;
    }

    this.saveAddress(dto).subscribe({
      next: () => {
        this.isSaving = false;
        this.snackBar.open(
          this.translate.instant('editAddress.success'),
          'Ok',
          { duration: 3000 }
        );
      },
      error: () => {
        this.isSaving = false;
        this.snackBar.open(
          this.translate.instant('editAddress.error'),
          this.translate.instant('form.close'),
          { duration: 3000 }
        );
      }
    });
  }
}
