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
import { GeocodingService } from '../../../geocoding/data-access/geocoding.service';
import { LocationResult } from '../../data-access/model/location-result';
import { LocationSearchService } from '../../data-access/location-search.service';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { ControlMapPickerComponent } from '../../../form/ui/control-map-picker/control-map-picker.component';
import { FormFieldModel } from '../../../form/data-access/model/form-field.model';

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
    TranslateModule,
    ControlMapPickerComponent,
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
  private geocodingService = inject(GeocodingService);
  private snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);

  addressForm!: FormGroup;
  isSaving = false;
  showMap = false;
  mapField!: FormFieldModel;

  countries$: Observable<CountryResponseDto[]> = of([]);
  filteredCountries$: Observable<CountryResponseDto[]> = of([]);
  regions$: Observable<RegionResponseDto[]> = of([]);
  filteredRegions$: Observable<RegionResponseDto[]> = of([]);
  suggestions$: Observable<(LocationResult | GeocodingSuggestionDto)[]> = of([]);
  supportedCountries: CountryResponseDto[] = [];
  supportedRegions: RegionResponseDto[] = [];

  private searchSubject = new Subject<string>();
  selectedCountry: CountryResponseDto | null = null;
  selectedRegion: RegionResponseDto | null = null;
  selectedResult: LocationResult | GeocodingSuggestionDto | null = null;
  isDisplayAddressEditing = false;

  get countryControl(): FormControl {
    return this.addressForm.get('country') as FormControl;
  }
  get regionControl(): FormControl {
    return this.addressForm.get('region') as FormControl;
  }
  get locationControl(): FormControl {
    return this.addressForm.get('location') as FormControl;
  }
  get formattedAddressControl(): FormControl {
    return this.addressForm.get('formattedAddressOverride') as FormControl;
  }

  ngOnInit(): void {
    this.addressForm = this.fb.group({
      country: [''],
      region: [''],
      location: [''],
      mapPicker: [null],
      formattedAddressOverride: ['']
    });

    // Build the map field model (used by ControlMapPickerComponent)
    this.mapField = {
      name: 'mapPicker',
      type: 'map',
      label: 'editAddress.map',
      dataSource: {
        type: 'reverse-geocode',
        search: (lng: number, lat: number) =>
          this.geocodingService.reverseGeocoding(
            lng, lat, undefined,
            'country,region,postcode,district,place,locality,neighborhood,street,address',
            this.locationSearchService.getLanguage()
          )
      },
      mapUpdateFields: { fullAddress: 'location' }
    };

    // When ControlMapPickerComponent patches 'location', sync selectedResult
    this.addressForm.get('location')!.valueChanges.subscribe(value => {
      if (value && typeof value === 'object') {
        this.selectedResult = value;
        const label = (value as any).fullAddress || (value as any).full_address || '';
        if (label) {
          this.formattedAddressControl.setValue(label, { emitEvent: false });
        }
      }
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

    if (this.existingAddress?.displayAddress || this.existingAddressFormatted || this.existingAddress?.formattedAddress) {
      const initialLabel = this.existingAddress?.displayAddress
        || this.existingAddressFormatted
        || this.existingAddress?.formattedAddress;
      this.formattedAddressControl.setValue(initialLabel, { emitEvent: false });
    }

    if (this.existingAddress?.displayAddress) {
      this.isDisplayAddressEditing = true;
    }

    if (this.existingAddress?.latitude != null && this.existingAddress?.longitude != null) {
      this.addressForm.get('mapPicker')?.setValue({
        latitude: Number(this.existingAddress.latitude),
        longitude: Number(this.existingAddress.longitude)
      }, { emitEvent: false });
    }
  }

  private loadCountriesAndPrefill(): void {
    this.countryService.listSupportedForLocation().subscribe(countries => {
      this.supportedCountries = countries;
      this.countries$ = of(countries);

      this.filteredCountries$ = this.addressForm.get('country')!.valueChanges.pipe(
        startWith(this.addressForm.get('country')!.value || ''),
        map(value => {
          const filterValue = typeof value === 'string' ? value.toLowerCase() : '';
          return this.supportedCountries.filter(c =>
            c.name.toLowerCase().includes(filterValue)
          );
        })
      );

      if (!this.existingAddress?.country) {
        return;
      }

      const existingCountryCode = this.existingAddress?.country?.countryCode;
      const matchingCountry = this.supportedCountries.find(c => c.countryCode === existingCountryCode);
      if (!matchingCountry) {
        return;
      }

      this.selectedCountry = matchingCountry;
      this.addressForm.get('country')!.setValue(matchingCountry);

      this.regionService.listByCountry(matchingCountry.countryCode).subscribe(regions => {
        this.supportedRegions = regions;
        this.regions$ = of(regions);

        this.filteredRegions$ = this.addressForm.get('region')!.valueChanges.pipe(
          startWith(this.addressForm.get('region')!.value || ''),
          map(value => {
            const filterValue = typeof value === 'string' ? value.toLowerCase() : '';
            return this.supportedRegions.filter(r =>
              r.name.toLowerCase().includes(filterValue)
            );
          })
        );

        if (this.existingAddress?.region) {
          const existingRegionCode = this.existingAddress?.region?.regionShortCode;
          const matchingRegion = this.supportedRegions.find(r => r.regionShortCode === existingRegionCode);
          if (matchingRegion) {
            this.selectedRegion = matchingRegion;
            this.addressForm.get('region')!.setValue(matchingRegion);
          }
        }

        if (this.existingPlaceName) {
          this.addressForm.get('location')!.setValue(this.existingPlaceName);
        } else if (this.existingAddressFormatted) {
          this.addressForm.get('location')!.setValue(this.existingAddressFormatted);
        }
      });
    });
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
    this.addressForm.get('region')!.setValue('');
    this.addressForm.get('location')!.setValue('');
    this.addressForm.get('formattedAddressOverride')!.setValue('');

    this.regionService.listByCountry(country.countryCode).subscribe(regions => {
      this.supportedRegions = regions;
      this.regions$ = of(regions);
      this.filteredRegions$ = this.addressForm.get('region')!.valueChanges.pipe(
        startWith(this.addressForm.get('region')!.value || ''),
        map(value => {
          const filterValue = typeof value === 'string' ? value.toLowerCase() : '';
          return this.supportedRegions.filter(r =>
            r.name.toLowerCase().includes(filterValue)
          );
        })
      );
    });
  }

  onRegionSelected(region: RegionResponseDto): void {
    this.selectedRegion = region;
    this.selectedResult = null;
    this.addressForm.get('location')!.setValue('');
    this.addressForm.get('formattedAddressOverride')!.setValue('');
  }

  onLocationInput(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.searchSubject.next(value);
  }

  onLocationSelected(result: any): void {
    this.selectedResult = result;
    const label = result.fullAddress || result.displayAddress || result.full_address || '';
    if (label && this.isDisplayAddressEditing) {
      this.addressForm.get('formattedAddressOverride')!.setValue(label, { emitEvent: false });
    }
  }

  enableDisplayAddressEditing(): void {
    this.isDisplayAddressEditing = true;

    if (!this.formattedAddressControl.value) {
      const baseLabel = this.existingAddress?.displayAddress
        || this.existingAddressFormatted
        || this.existingAddress?.formattedAddress
        || (this.selectedResult as any)?.fullAddress
        || (this.selectedResult as any)?.full_address
        || '';

      if (baseLabel) {
        this.formattedAddressControl.setValue(baseLabel, { emitEvent: false });
      }
    }
  }

  toggleMap(): void {
    this.showMap = !this.showMap;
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
    this.isSaving = true;
    let dto: any;
    const override = this.formattedAddressControl.value?.trim();

    if (!this.selectedResult) {
      const existingAddressPayload = this.buildExistingAddressPayload(override);
      if (!existingAddressPayload) {
        this.isSaving = false;
        this.snackBar.open(
          this.translate.instant('editAddress.selectLocation'),
          this.translate.instant('form.close'),
          { duration: 3000 }
        );
        return;
      }

      dto = this.searchMode === 'unified'
        ? { address: existingAddressPayload }
        : existingAddressPayload;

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
      return;
    }

    if (this.isLocationResult(this.selectedResult) && this.selectedResult.isPlace) {
      dto = { placeAliasName: this.selectedResult.placeAliasName };
    } else {
      const geo = this.isLocationResult(this.selectedResult)
        ? this.selectedResult.geocodingData
        : this.selectedResult;

      if (!geo) {
        this.isSaving = false;
        return;
      }

      const addressPayload = this.locationSearchService.buildAddressDto(
        geo,
        this.selectedCountry?.countryCode,
        this.selectedRegion?.regionCode
      );

      const resolvedDisplayAddress = this.resolveDisplayAddressForSave(override);
      (addressPayload as any).displayAddress = resolvedDisplayAddress;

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

  private buildExistingAddressPayload(override?: string): any | null {
    if (!this.existingAddress) {
      return null;
    }

    const formattedAddress = this.existingAddress?.formattedAddress
      || this.existingAddressFormatted;

    if (!formattedAddress || !this.existingAddress?.latitude || !this.existingAddress?.longitude) {
      return null;
    }

    return {
      countryCode: this.existingAddress?.country?.countryCode,
      regionCode: this.existingAddress?.region?.regionShortCode,
      latitude: this.existingAddress?.latitude,
      longitude: this.existingAddress?.longitude,
      formattedAddress,
      displayAddress: this.resolveDisplayAddressForSave(override),
      number: this.existingAddress?.number || undefined,
    };
  }

  private resolveDisplayAddressForSave(override?: string): string | null {
    if (this.isDisplayAddressEditing) {
      const edited = override?.trim();
      return edited ? edited : null;
    }

    return this.existingAddress?.displayAddress ?? null;
  }
}
