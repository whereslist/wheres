import { Component, ElementRef, inject, OnInit, ViewChild } from '@angular/core';
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators, FormArray } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { AsyncPipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { EventService, UpdateEventDetailsDto } from '../../../event/data-access/event.service';
import { EventProfileResponse, ScheduleItemResponse } from '../../../event/data-access/model/event-profile-response';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { ActivatedRoute } from '@angular/router';
import { CountryService } from '../../../country/data-access/country.service';
import { RegionService } from '../../../region/data-access/region.service';
import { GeocodingService } from '../../../geocoding/data-access/geocoding.service';
import { SearchService } from '../../../search/data-access/search.service';
import { CountryResponseDto } from '../../../country/data-access/model/country-response.dto';
import { RegionResponseDto } from '../../../region/data-access/model/region-response.dto';
import { Observable, of, Subject, forkJoin } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap, startWith, map, catchError } from 'rxjs/operators';
import { TranslateService } from "@ngx-translate/core";

/**
 * Unified location result that can be either a Place or a geocoded Address
 */
export interface LocationResult {
  displayName: string;
  displaySecondary: string;
  isPlace: boolean;
  placeAliasName?: string;
  geocodingData?: any;
}

@Component({
  selector: 'app-update-event',
  imports: [
    ReactiveFormsModule,
    MatIconModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatAutocompleteModule,
    MatCardModule,
    RouterModule,
    AsyncPipe
  ],
  templateUrl: './update-event.component.html',
  styleUrl: './update-event.component.css'
})
export class UpdateEventComponent implements OnInit {
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;

  private fb = inject(FormBuilder);
  private eventService = inject(EventService);
  private navigationService = inject(NavigationService);
  private snackBar = inject(MatSnackBar);
  private route = inject(ActivatedRoute);
  private countryService = inject(CountryService);
  private regionService = inject(RegionService);
  private geocodingService = inject(GeocodingService);
  private searchService = inject(SearchService);
  private translate = inject(TranslateService);

  event: EventProfileResponse | null = null;
  scheduleData: ScheduleItemResponse[] = [];
  // FormArray-based schedule editor
  scheduleArray!: FormArray;

  // person suggestions per schedule index (for autocomplete dropdown)
  personSuggestions: Array<Array<any>> = [];
  // selected participants per schedule index (multiple participants per item)
  selectedParticipants: Array<Array<{aliasName: string | null, name: string, photoUrl?: string}>> = [];
  // index of schedule item currently focused for person autocomplete
  focusedScheduleIndex: number | null = null;
  // timer to delay blur so optionSelected can fire first
  private blurTimer: any = null;
  editForm!: FormGroup;
  addressForm!: FormGroup;
  isLoading = true;
  isSaving = false;
  isSavingAddress = false;
  scheduleDirty = false;
  expandedDescriptions = new Set<number>();

  // Address autocomplete data
  countries$: Observable<CountryResponseDto[]> = of([]);
  filteredCountries$: Observable<CountryResponseDto[]> = of([]);
  regions$: Observable<RegionResponseDto[]> = of([]);
  filteredRegions$: Observable<RegionResponseDto[]> = of([]);
  locationSuggestions$: Observable<LocationResult[]> = of([]);

  private locationSearchSubject = new Subject<string>();
  selectedCountry: CountryResponseDto | null = null;
  selectedRegion: RegionResponseDto | null = null;
  selectedLocation: LocationResult | null = null;

  get isAnyDirty(): boolean {
    return this.editForm?.dirty || this.scheduleDirty || (this.scheduleArray?.dirty ?? false);
  }

  toggleDescription(index: number): void {
    if (this.expandedDescriptions.has(index)) {
      this.expandedDescriptions.delete(index);
    } else {
      this.expandedDescriptions.add(index);
    }
  }

  hasDescription(index: number): boolean {
    const ctrl = this.scheduleArray.at(index);
    return !!ctrl?.get('description')?.value;
  }

  isDescriptionExpanded(index: number): boolean {
    return this.expandedDescriptions.has(index) || this.hasDescription(index);
  }

  // Form control getters for template binding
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
    const aliasName = this.route.snapshot.paramMap.get('id');
    if (aliasName) {
      this.loadEventByAlias(aliasName);
    } else {
      this.isLoading = false;
      this.navigationService.back();
    }
  }

  private loadEventByAlias(aliasName: string): void {
    this.eventService.findByAliasName(aliasName).subscribe({
      next: (event: EventProfileResponse) => {
        this.event = event;
        this.initializeForm();
        // Load schedule separately
        this.eventService.getSchedule(aliasName).subscribe({
          next: (schedule) => {
            this.scheduleData = schedule;
            this.initializeScheduleForm();
            this.isLoading = false;
          },
          error: () => {
            this.scheduleData = [];
            this.initializeScheduleForm();
            this.isLoading = false;
          }
        });
      },
      error: () => {
        this.isLoading = false;
        this.snackBar.open(this.translate.instant('editEvent.loadError'), this.translate.instant('form.close'), { duration: 3000 });
      }
    });
  }

  private initializeForm(): void {
    this.editForm = this.fb.group({
      name: [this.event?.profile?.name || '', Validators.required],
      description: [this.event?.profile?.description || ''],
      aliasName: [this.event?.aliasName || '', Validators.required],
      startDate: [this.formatDateForInput(this.event?.startDate)],
      endDate: [this.formatDateForInput(this.event?.endDate)],
      capacity: [this.event?.capacity || null],
      externalUrl: [this.event?.externalUrl || '']
    });

    // Initialize address form separately
    this.addressForm = this.fb.group({
      country: [''],
      region: [{ value: '', disabled: true }],
      location: [{ value: '', disabled: true }]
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

    // Setup location search
    this.setupLocationSearch();
  }

  private initializeScheduleForm(): void {
    const initial = this.scheduleData;
    this.scheduleArray = this.fb.array(
      initial.map(it => this.fb.group({
        name: [it.name || '', Validators.required],
        description: [it.description || ''],
        startDateTime: [it.startDateTime || ''],
        endDateTime: [it.endDateTime || ''],
        orderIndex: [it.orderIndex ?? null]
      }))
    );

    // init suggestions arrays, participants, and expanded descriptions
    this.expandedDescriptions.clear();
    this.selectedParticipants = [];
    this.personSuggestions = [];
    for (let i = 0; i < initial.length; i++) {
      this.personSuggestions[i] = [];
      this.selectedParticipants[i] = (initial[i].participants || []).map(p => ({
        aliasName: p.aliasName || null,
        name: p.name,
        photoUrl: p.photoUrl || undefined
      }));
    }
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

    // Pre-fill country and region from existing event address
    if (this.event?.address?.country) {
      this.countryService.list().subscribe(countries => {
        const existingCountryCode = this.event?.address?.country?.countryCode;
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
          if (this.event?.address?.region) {
            this.regionService.listByCountry(matchingCountry.countryCode).subscribe(regions => {
              const existingRegionCode = this.event?.address?.region?.regionShortCode;
              const matchingRegion = regions.find(r => r.regionShortCode === existingRegionCode);
              if (matchingRegion) {
                this.selectedRegion = matchingRegion;
                this.addressForm.get('region')!.setValue(matchingRegion);

                // Enable location field and show current location
                this.addressForm.get('location')!.enable();
                // Show place name if linked to a place, otherwise show address
                if (this.event?.placeName) {
                  this.addressForm.get('location')!.setValue(this.event.placeName);
                } else if (this.event?.addressFormatted) {
                  this.addressForm.get('location')!.setValue(this.event.addressFormatted);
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
    this.selectedLocation = null;

    // Enable region field and load regions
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
    this.selectedLocation = null;

    // Enable location field
    this.addressForm.get('location')!.enable();
    this.addressForm.get('location')!.setValue('');
  }

  private setupLocationSearch(): void {
    this.locationSuggestions$ = this.locationSearchSubject.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      switchMap(query => {
        if (!query || query.length < 2) {
          return of([]);
        }
        return this.searchUnifiedLocations(query);
      })
    );
  }

  /**
   * Unified search that combines Places from Elasticsearch and Addresses from Geocoding API
   */
  private searchUnifiedLocations(query: string): Observable<LocationResult[]> {
    // Search places from Elasticsearch (always)
    const places$ = this.searchService.autoSuggestionSearch(query, 0).pipe(
      map(response => {
        const places = (response.results || []).filter((item: any) => item.type === 'places');
        return places.map((place: any): LocationResult => ({
          displayName: place.addressFormatted
            ? `${place.name} - ${place.addressFormatted}`
            : place.name,
          displaySecondary: place.addressFormatted || '',
          isPlace: true,
          placeAliasName: place.aliasName
        }));
      }),
      catchError(() => of([]))
    );

    // Search addresses from Geocoding API (only if country and region are selected)
    let geocoding$: Observable<LocationResult[]> = of([]);
    if (this.selectedCountry && this.selectedRegion) {
      geocoding$ = this.geocodingService.forwardGeocoding(
        query,
        this.selectedCountry.countryCodeAlpha2.toLowerCase(),
        this.selectedRegion.regionShortCode.toLowerCase(),
        'street'
      ).pipe(
        map(addresses => addresses.map((addr: any): LocationResult => ({
          displayName: addr.fullAddress,
          displaySecondary: '',
          isPlace: false,
          geocodingData: addr
        }))),
        catchError(() => of([]))
      );
    }

    // Combine both results: places first, then geocoded addresses
    return forkJoin([places$, geocoding$]).pipe(
      map(([places, addresses]) => [...places, ...addresses])
    );
  }

  onLocationInput(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.locationSearchSubject.next(value);
  }

  onLocationSelected(location: LocationResult): void {
    this.selectedLocation = location;
  }

  displayCountry(country: CountryResponseDto): string {
    return country ? country.name : '';
  }

  displayRegion(region: RegionResponseDto): string {
    return region ? region.name : '';
  }

  displayLocation(location: LocationResult | string): string {
    if (!location) return '';
    if (typeof location === 'string') return location;
    return location.displayName || '';
  }

  saveAddress(): void {
    if (!this.event || !this.selectedLocation) {
      this.snackBar.open(this.translate.instant('editEvent.invalidLocation'), this.translate.instant('form.close'), { duration: 3000 });
      return;
    }

    this.isSavingAddress = true;

    let addressDto: any = {};

    if (this.selectedLocation.isPlace) {
      // User selected an existing place
      addressDto = {
        placeAliasName: this.selectedLocation.placeAliasName
      };
    } else if (this.selectedLocation.geocodingData && this.selectedCountry) {
      // User selected a geocoded address
      const geo = this.selectedLocation.geocodingData;
      const context = geo.context || {};

      let streetName = '';
      if (geo.featureType === 'street') {
        streetName = geo.name;
      }

      addressDto = {
        address: {
          latitude: geo.latitude,
          longitude: geo.longitude,
          countryCode: this.selectedCountry.countryCode,
          regionCode: this.selectedRegion?.regionCode,
          formattedAddress: geo.fullAddress,
          streetName: streetName,
          postalCode: context.postcode?.name,
          districtName: context.district?.name,
          cityName: context.place?.name,
          localityName: context.locality?.name,
          neighborhoodName: context.neighborhood?.name
        }
      };
    }

    this.eventService.updateAddress(this.event.aliasName, addressDto).subscribe({
      next: () => {
        this.isSavingAddress = false;
        // Update local event object
        if (this.event) {
          this.event.addressFormatted = this.selectedLocation!.displayName;
          if (this.selectedLocation!.isPlace) {
            this.event.placeName = this.selectedLocation!.displayName.split(' - ')[0];
          }
        }
        this.snackBar.open(this.translate.instant('editEvent.locationSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isSavingAddress = false;
        this.snackBar.open(this.translate.instant('editEvent.locationError'), this.translate.instant('form.close'), { duration: 3000 });
      }
    });
  }

  private formatDateForInput(dateStr: string | null | undefined): string {
    if (!dateStr) return '';
    // Convert ISO string to datetime-local format (YYYY-MM-DDTHH:mm)
    const date = new Date(dateStr);
    return date.toISOString().slice(0, 16);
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
    if (!this.event) return;

    this.isSaving = true;
    this.eventService.uploadPhoto(this.event.aliasName, file).subscribe({
      next: (response: EventProfileResponse) => {
        this.isSaving = false;
        if (this.event && response?.profile?.photoUrl) {
          this.event.profile.photoUrl = response.profile.photoUrl;
        }
        this.snackBar.open(this.translate.instant('editEvent.photoSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isSaving = false;
        this.snackBar.open(this.translate.instant('editEvent.photoError'), this.translate.instant('form.close'), { duration: 3000 });
      }
    });
  }

  // Schedule editor helpers
  addScheduleItem(): void {
    if (!this.scheduleArray) return;
    const control = this.fb.group({
      name: ['', Validators.required],
      description: [''],
      startDateTime: [''],
      endDateTime: [''],
      orderIndex: [this.scheduleArray.length]
    });
    this.scheduleArray.push(control);
    this.personSuggestions.push([]);
    this.selectedParticipants.push([]);
    this.scheduleDirty = true;
  }

  removeScheduleItem(index: number): void {
    if (!this.scheduleArray) return;
    this.scheduleArray.removeAt(index);
    this.personSuggestions.splice(index, 1);
    this.selectedParticipants.splice(index, 1);
    this.expandedDescriptions.delete(index);
    this.scheduleDirty = true;
  }

  moveUp(index: number): void {
    if (!this.scheduleArray || index <= 0) return;
    const arr = this.scheduleArray.controls.map(c => c.value);
    const tmp = arr[index - 1];
    arr[index - 1] = arr[index];
    arr[index] = tmp;
    // rebuild formarray
    const newFa = this.fb.array(arr.map(it => this.fb.group(it)));
    this.scheduleArray.clear();
    newFa.controls.forEach(c => this.scheduleArray.push(c));
    // also swap participants
    const tmpP = this.selectedParticipants[index - 1];
    this.selectedParticipants[index - 1] = this.selectedParticipants[index];
    this.selectedParticipants[index] = tmpP;
    this.scheduleDirty = true;
  }

  moveDown(index: number): void {
    if (!this.scheduleArray || index >= this.scheduleArray.length - 1) return;
    this.moveUp(index + 1);
  }

  onPersonInput(index: number, value: string): void {
    if (!value || value.trim().length < 2) {
      this.personSuggestions[index] = [];
      return;
    }
    this.searchService.searchPersons(value, 0).subscribe({
      next: res => {
        const items = (res.results || []).map((r: any) => ({
          aliasName: r.aliasName,
          name: r.name || r.displayName || r.aliasName,
          photoUrl: r.profilePhoto || r.photoUrl || r.avatar
        }));
        this.personSuggestions[index] = items;
      },
      error: () => this.personSuggestions[index] = []
    });
  }

  addParticipant(scheduleIndex: number, person: any): void {
    // Cancel pending blur — user selected from autocomplete, so blur should not add free-text
    if (this.blurTimer) {
      clearTimeout(this.blurTimer);
      this.blurTimer = null;
    }
    if (!this.selectedParticipants[scheduleIndex]) {
      this.selectedParticipants[scheduleIndex] = [];
    }
    // Avoid duplicates
    const exists = this.selectedParticipants[scheduleIndex].some(p =>
      (p.aliasName && p.aliasName === person.aliasName) ||
      (!p.aliasName && !person.aliasName && p.name === person.name)
    );
    if (!exists) {
      this.selectedParticipants[scheduleIndex].push({
        aliasName: person.aliasName || null,
        name: person.name,
        photoUrl: person.photoUrl
      });
      this.scheduleDirty = true;
    }
    this.personSuggestions[scheduleIndex] = [];
  }

  removeParticipant(scheduleIndex: number, participantIndex: number): void {
    this.selectedParticipants[scheduleIndex].splice(participantIndex, 1);
    this.scheduleDirty = true;
  }

  onPersonBlur(index: number, inputEl: HTMLInputElement): void {
    const typedValue = inputEl.value;
    // Delay to allow optionSelected (addParticipant) to fire first and cancel this
    this.blurTimer = setTimeout(() => {
      this.blurTimer = null;
      if (typedValue && typedValue.trim()) {
        this.addParticipant(index, { aliasName: null, name: typedValue.trim() });
      }
      inputEl.value = '';
    }, 200);
  }

  saveChanges(): void {
    if (!this.event) return;

    // Validate main form
    if (this.editForm.invalid) {
      this.editForm.markAllAsTouched();
      this.snackBar.open(this.translate.instant('editEvent.formInvalid'), this.translate.instant('form.close'), { duration: 3000 });
      return;
    }

    // Validate schedule items (each must have a name)
    if (this.scheduleArray) {
      for (let i = 0; i < this.scheduleArray.length; i++) {
        const ctrl = this.scheduleArray.at(i);
        if (ctrl.get('name')?.invalid) {
          ctrl.get('name')?.markAsTouched();
          this.snackBar.open(this.translate.instant('editEvent.scheduleItemNameRequired'), this.translate.instant('form.close'), { duration: 3000 });
          return;
        }
      }
    }

    this.isSaving = true;
    const formValue = this.editForm.value;

    const updateDto: UpdateEventDetailsDto = {
      name: formValue.name,
      description: formValue.description,
      aliasName: formValue.aliasName,
      startDate: formValue.startDate ? new Date(formValue.startDate).toISOString() : undefined,
      endDate: formValue.endDate ? new Date(formValue.endDate).toISOString() : undefined,
      capacity: formValue.capacity,
      externalUrl: formValue.externalUrl
    };

    // Always send schedule (even empty array, to allow clearing)
    if (this.scheduleArray) {
      updateDto.schedule = this.scheduleArray.controls.map((c, idx) => ({
        name: c.get('name')!.value,
        description: c.get('description')!.value || null,
        startDateTime: c.get('startDateTime')!.value || null,
        endDateTime: c.get('endDateTime')!.value || null,
        orderIndex: idx,
        participants: (this.selectedParticipants[idx] || []).map(p => ({
          personAliasName: p.aliasName || null,
          personName: p.name || null
        }))
      }));
    }

    this.eventService.updateDetails(this.event.aliasName, updateDto).subscribe({
      next: () => {
        this.isSaving = false;
        this.editForm.markAsPristine();
        this.scheduleDirty = false;
        // Update local event object
        if (this.event) {
          this.event.profile.name = formValue.name;
          this.event.profile.description = formValue.description;
          this.event.aliasName = formValue.aliasName;
          this.event.capacity = formValue.capacity;
          this.event.externalUrl = formValue.externalUrl;
        }
        this.snackBar.open(this.translate.instant('editEvent.saveSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isSaving = false;
        this.snackBar.open(this.translate.instant('editEvent.saveError'), this.translate.instant('form.close'), { duration: 3000 });
      }
    });
  }
}
