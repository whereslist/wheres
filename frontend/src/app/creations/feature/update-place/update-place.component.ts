import { Component, ElementRef, inject, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { AsyncPipe } from '@angular/common';
import { PlaceService, UpdatePlaceDetailsDto, OpeningHourDto } from '../../../place/data-access/place.service';
import { PlaceResponse } from '../../../place/data-access/place-response';
import { SelectionPlaceService } from '../../../place/data-access/selection-place.service';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { ActivatedRoute } from '@angular/router';
import { EditOpeningHoursModalComponent, OpeningHourEntry } from '../../../opening-hour/ui/edit-opening-hours-modal/edit-opening-hours-modal.component';
import { OpeningHourListComponent } from '../../../opening-hour/ui/opening-hour-list/opening-hour-list.component';
import { CountryService } from '../../../country/data-access/country.service';
import { RegionService } from '../../../region/data-access/region.service';
import { GeocodingService } from '../../../geocoding/data-access/geocoding.service';
import { CountryResponseDto } from '../../../country/data-access/model/country-response.dto';
import { RegionResponseDto } from '../../../region/data-access/model/region-response.dto';
import { GeocodingSuggestionDto } from '../../../geocoding/data-access/model/geocoding-suggestion.dto';
import { Observable, of, Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap, startWith, map } from 'rxjs/operators';
import { TranslateService } from "@ngx-translate/core";

@Component({
  selector: 'app-update-place',
  imports: [
    ReactiveFormsModule,
    MatIconModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatCheckboxModule,
    MatSelectModule,
    MatAutocompleteModule,
    AsyncPipe,
    OpeningHourListComponent
  ],
  templateUrl: './update-place.component.html',
  styleUrl: './update-place.component.css'
})
export class UpdatePlaceComponent implements OnInit {
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;

  private fb = inject(FormBuilder);
  private placeService = inject(PlaceService);
  private selectionPlaceService = inject(SelectionPlaceService);
  private navigationService = inject(NavigationService);
  private snackBar = inject(MatSnackBar);
  private dialog = inject(MatDialog);
  private route = inject(ActivatedRoute);
  private countryService = inject(CountryService);
  private regionService = inject(RegionService);
  private geocodingService = inject(GeocodingService);
  private translate = inject(TranslateService);

  place: PlaceResponse | null = null;
  editForm!: FormGroup;
  addressForm!: FormGroup;
  isLoading = true;
  isSaving = false;
  isSavingAddress = false;
  hasOpeningHours = false;

  // Address autocomplete data
  countries$: Observable<CountryResponseDto[]> = of([]);
  filteredCountries$: Observable<CountryResponseDto[]> = of([]);
  regions$: Observable<RegionResponseDto[]> = of([]);
  filteredRegions$: Observable<RegionResponseDto[]> = of([]);
  addressSuggestions$: Observable<GeocodingSuggestionDto[]> = of([]);

  private addressSearchSubject = new Subject<string>();
  selectedCountry: CountryResponseDto | null = null;
  selectedRegion: RegionResponseDto | null = null;
  selectedAddress: GeocodingSuggestionDto | null = null;

  // Form control getters for template binding
  get countryControl(): FormControl {
    return this.addressForm.get('country') as FormControl;
  }
  get regionControl(): FormControl {
    return this.addressForm.get('region') as FormControl;
  }
  get addressControl(): FormControl {
    return this.addressForm.get('address') as FormControl;
  }

  // Helper getters for nested properties
  get placeName(): string {
    return this.place?.profile?.name || this.place?.name || '';
  }

  get placePhotoUrl(): string | undefined {
    return this.place?.profile?.photoUrl || this.place?.photoUrl;
  }

  get placeOpeningHours(): Record<number, unknown[]> | undefined {
    return this.place?.openingHours || this.place?.openingHoursByDay;
  }

  ngOnInit(): void {
    // Try to get the place from selection service first
    this.place = this.selectionPlaceService.getItem();

    if (this.place) {
      this.initializeForm();
      this.updateHasOpeningHours();
      this.isLoading = false;
    } else {
      // If not in selection service, try to load from route param
      const aliasName = this.route.snapshot.paramMap.get('id');
      if (aliasName) {
        this.loadPlaceByAlias(aliasName);
      } else {
        this.isLoading = false;
        this.navigationService.back();
      }
    }
  }

  private loadPlaceByAlias(aliasName: string): void {
    this.placeService.findByAliasName(aliasName).subscribe({
      next: (place: PlaceResponse) => {
        this.place = place;
        this.initializeForm();
        this.updateHasOpeningHours();
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
        this.snackBar.open(this.translate.instant('editPlace.loadError'), this.translate.instant('form.close'), { duration: 3000 });
      }
    });
  }

  private initializeForm(): void {
    // Use the nested structure from the API response
    const name = this.place?.profile?.name || this.place?.name || '';
    const description = this.place?.profile?.description || this.place?.description || '';
    const aliasName = this.place?.aliasName || '';
    const category = this.place?.category || '';
    const addressFormatted = this.place?.addressFormatted || '';
    const isCommercial = this.place?.filter?.isCommercial ?? this.place?.isCommercial ?? false;
    const isMobile = this.place?.filter?.isMobile ?? this.place?.isMobile ?? false;
    const isNature = this.place?.filter?.isNature ?? this.place?.isNature ?? false;
    const isResidence = this.place?.filter?.isResidence ?? this.place?.isResidence ?? false;
    const isPublicSpace = this.place?.filter?.isPublicSpace ?? this.place?.isPublicSpace ?? false;

    this.editForm = this.fb.group({
      name: [name, Validators.required],
      description: [description],
      aliasName: [aliasName, Validators.required],
      category: [category],
      isCommercial: [isCommercial],
      isMobile: [isMobile],
      isNature: [isNature],
      isResidence: [isResidence],
      isPublicSpace: [isPublicSpace]
    });

    // Initialize address form separately
    this.addressForm = this.fb.group({
      country: [''],
      region: [{ value: '', disabled: true }],
      address: [{ value: '', disabled: true }]
    });

    // Sync selectedCountry when form value changes
    this.addressForm.get('country')!.valueChanges.subscribe(value => {
      if (value && typeof value === 'object' && value.countryCode) {
        this.selectedCountry = value;
      }
    });

    // Sync selectedRegion when form value changes
    this.addressForm.get('region')!.valueChanges.subscribe(value => {
      if (value && typeof value === 'object' && value.regionShortCode) {
        this.selectedRegion = value;
      }
    });

    // Load countries and pre-fill location
    this.loadCountriesAndPrefill();

    // Setup address search
    this.setupAddressSearch();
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

    // Pre-fill country and region from existing place address
    if (this.place?.address?.country) {
      this.countryService.list().subscribe(countries => {
        const existingCountryCode = this.place?.address?.country?.countryCode;
        const matchingCountry = countries.find(c => c.countryCode === existingCountryCode);
        if (matchingCountry) {
          this.selectedCountry = matchingCountry;
          this.addressForm.get('country')!.setValue(matchingCountry);

          // Enable and load regions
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

          // Pre-fill region
          if (this.place?.address?.region) {
            this.regionService.listByCountry(matchingCountry.countryCode).subscribe(regions => {
              const existingRegionCode = this.place?.address?.region?.regionShortCode;
              const matchingRegion = regions.find(r => r.regionShortCode === existingRegionCode);
              if (matchingRegion) {
                this.selectedRegion = matchingRegion;
                this.addressForm.get('region')!.setValue(matchingRegion);

                // Enable address field and show current address
                this.addressForm.get('address')!.enable();
                if (this.place?.addressFormatted) {
                  this.addressForm.get('address')!.setValue(this.place.addressFormatted);
                }
              }
            });
          }
        }
      });
    }
  }

  onCountrySelected(country: CountryResponseDto): void {
    this.selectedCountry = country;
    this.selectedRegion = null;
    this.selectedAddress = null;

    // Enable region field and load regions
    this.addressForm.get('region')!.enable();
    this.addressForm.get('region')!.setValue('');
    this.addressForm.get('address')!.disable();
    this.addressForm.get('address')!.setValue('');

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
    this.selectedAddress = null;

    // Enable address field
    this.addressForm.get('address')!.enable();
    this.addressForm.get('address')!.setValue('');
  }

  private setupAddressSearch(): void {
    this.addressSuggestions$ = this.addressSearchSubject.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      switchMap(query => {
        if (!query || query.length < 3 || !this.selectedCountry || !this.selectedRegion) {
          return of([]);
        }
        return this.geocodingService.forwardGeocoding(
          query,
          this.selectedCountry.countryCodeAlpha2.toLowerCase(),
          this.selectedRegion.regionShortCode.toLowerCase(),
          'street'
        );
      })
    );
  }

  onAddressInput(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.addressSearchSubject.next(value);
  }

  onAddressSelected(suggestion: GeocodingSuggestionDto): void {
    this.selectedAddress = suggestion;
  }

  displayCountry(country: CountryResponseDto): string {
    return country ? country.name : '';
  }

  displayRegion(region: RegionResponseDto): string {
    return region ? region.name : '';
  }

  displayAddress(suggestion: GeocodingSuggestionDto | string): string {
    if (!suggestion) return '';
    if (typeof suggestion === 'string') return suggestion;
    return suggestion.fullAddress || '';
  }

  saveAddress(): void {
    if (!this.place || !this.selectedAddress || !this.selectedCountry) {
      this.snackBar.open(this.translate.instant('editPlace.invalidAddress'), this.translate.instant('form.close'), { duration: 3000 });
      return;
    }

    this.isSavingAddress = true;

    const context = this.selectedAddress.context || {};
    let streetName = '';
    if (this.selectedAddress.featureType === 'street') {
      streetName = this.selectedAddress.name;
    }

    const addressDto = {
      latitude: this.selectedAddress.latitude,
      longitude: this.selectedAddress.longitude,
      countryCode: this.selectedCountry.countryCode,
      regionCode: this.selectedRegion?.regionCode,
      formattedAddress: this.selectedAddress.fullAddress,
      streetName: streetName,
      postalCode: context.postcode?.name,
      districtName: context.district?.name,
      cityName: context.place?.name,
      localityName: context.locality?.name,
      neighborhoodName: context.neighborhood?.name
    };

    this.placeService.updateAddress(this.place.aliasName, addressDto).subscribe({
      next: () => {
        this.isSavingAddress = false;
        // Update local place object
        if (this.place) {
          this.place.addressFormatted = this.selectedAddress!.fullAddress;
        }
        this.snackBar.open(this.translate.instant('editPlace.addressSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isSavingAddress = false;
        this.snackBar.open(this.translate.instant('editPlace.addressError'), this.translate.instant('form.close'), { duration: 3000 });
      }
    });
  }

  private updateHasOpeningHours(): void {
    const openingHours = this.place?.openingHours || this.place?.openingHoursByDay;
    this.hasOpeningHours = !!(openingHours && Object.keys(openingHours).length > 0);
  }

  goBack(): void {
    this.navigationService.back();
  }

  openPhotoUpload(): void {
    this.fileInput.nativeElement.click();
  }

  onPhotoSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files[0]) {
      const file = input.files[0];
      this.uploadPhoto(file);
    }
  }

  private uploadPhoto(file: File): void {
    if (!this.place) return;

    this.isSaving = true;
    this.placeService.uploadPhotoMultipart(this.place.aliasName, file).subscribe({
      next: (response: PlaceResponse) => {
        this.isSaving = false;
        if (this.place) {
          // Update photo URL from nested response structure
          const newPhotoUrl = response?.profile?.photoUrl || response?.photoUrl;
          if (newPhotoUrl) {
            if (this.place.profile) {
              this.place.profile.photoUrl = newPhotoUrl;
            }
            this.place.photoUrl = newPhotoUrl;
          }
        }
        this.snackBar.open(this.translate.instant('editPlace.photoSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isSaving = false;
        this.snackBar.open(this.translate.instant('editPlace.photoError'), this.translate.instant('form.close'), { duration: 3000 });
      }
    });
  }

  openOpeningHoursModal(): void {
    if (!this.place) return;
    const openingHours = this.place.openingHours || this.place.openingHoursByDay;
    const dialogRef = this.dialog.open(EditOpeningHoursModalComponent, {
      data: { openingHoursByDay: openingHours },
      width: '500px'
    });

    dialogRef.afterClosed().subscribe((result: OpeningHourEntry[] | null) => {
      if (result && this.place) {
        // Convert OpeningHourEntry[] to OpeningHourDto[]
        const openingHourDtos: OpeningHourDto[] = result.map(entry => ({
          dayOfWeek: entry.dayOfWeek,
          openingTime: entry.openingTime,
          closingTime: entry.closingTime
        }));

        // Save the opening hours to the backend
        this.isSaving = true;
        this.placeService.updateOpeningHours(this.place.aliasName, openingHourDtos).subscribe({
          next: () => {
            this.isSaving = false;
            // Reload place data to get updated hours
            this.loadPlaceByAlias(this.place!.aliasName);
            this.snackBar.open(this.translate.instant('editPlace.hoursSuccess'), 'Ok', { duration: 3000 });
          },
          error: () => {
            this.isSaving = false;
            this.snackBar.open(this.translate.instant('editPlace.hoursError'), this.translate.instant('form.close'), { duration: 3000 });
          }
        });
      }
    });
  }

  saveChanges(): void {
    if (!this.place || this.editForm.invalid) return;

    this.isSaving = true;
    const formValue = this.editForm.value;

    const updateDto: UpdatePlaceDetailsDto = {
      name: formValue.name,
      description: formValue.description,
      aliasName: formValue.aliasName,
      category: formValue.category,
      isCommercial: formValue.isCommercial,
      isMobile: formValue.isMobile,
      isNature: formValue.isNature,
      isResidence: formValue.isResidence,
      isPublicSpace: formValue.isPublicSpace
    };

    this.placeService.updateDetails(this.place.aliasName, updateDto).subscribe({
      next: () => {
        this.isSaving = false;
        this.editForm.markAsPristine();
        // Update local place object
        if (this.place) {
          if (this.place.profile) {
            this.place.profile.name = formValue.name;
            this.place.profile.description = formValue.description;
          }
          this.place.name = formValue.name;
          this.place.description = formValue.description;
          this.place.aliasName = formValue.aliasName;
          this.place.category = formValue.category;
          this.place.isCommercial = formValue.isCommercial;
          this.place.isMobile = formValue.isMobile;
          this.place.isNature = formValue.isNature;
          this.place.isResidence = formValue.isResidence;
          this.place.isPublicSpace = formValue.isPublicSpace;
        }
        this.snackBar.open(this.translate.instant('editPlace.saveSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isSaving = false;
        this.snackBar.open(this.translate.instant('editPlace.saveError'), this.translate.instant('form.close'), { duration: 3000 });
      }
    });
  }
}
