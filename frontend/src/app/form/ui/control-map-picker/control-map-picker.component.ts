import {
  AfterViewInit,
  Component,
  DestroyRef,
  ElementRef,
  inject,
  Input,
  NgZone,
  OnDestroy,
  OnInit,
  ViewChild
} from '@angular/core';
import { AbstractControl, FormGroup } from '@angular/forms';
import { Map, Marker } from 'mapbox-gl';
import { environment } from "../../../../environments/environment";
import { FormFieldModel, ReverseGeocodeDataSource } from "../../data-access/model/form-field.model";
import { GeocodingSuggestionDto } from "../../../geocoding/data-access/model/geocoding-suggestion.dto";
import { takeUntilDestroyed } from "@angular/core/rxjs-interop";
import { createCartoonMarkerElement } from "../../../shared/util/cartoon-marker.util";


import { BehaviorSubject, startWith } from "rxjs";

@Component({
  selector: 'app-control-map-picker',
  imports: [],
  templateUrl: './control-map-picker.component.html',
  styleUrl: './control-map-picker.component.css'
})
export class ControlMapPickerComponent implements AfterViewInit, OnDestroy, OnInit {

  @Input() formGroup!: FormGroup;
  @Input() field!: FormFieldModel;

  @ViewChild('map') mapContainer!: ElementRef;
  private zone = inject(NgZone);
  private destroyRef = inject(DestroyRef);

  public map?: Map;
  public marker?: Marker;

  public isDisabled = new BehaviorSubject<boolean>(true);
  private myControl!: AbstractControl;

  ngOnInit(): void {
    const control = this.formGroup.get(this.field.name);
    if (!control) {
      return;
    }
    this.myControl = control;
    this.isDisabled.next(this.myControl.disabled);

    const dependencyName = this.field.dependsOn
      ? (Array.isArray(this.field.dependsOn) ? this.field.dependsOn[0] : this.field.dependsOn)
      : null;

    if (dependencyName) {
      const dependencyControl = this.formGroup.get(dependencyName);
      if (dependencyControl) {

        dependencyControl.valueChanges.pipe(
          startWith(dependencyControl.value),
          takeUntilDestroyed(this.destroyRef)
        ).subscribe(newDependencyValue => {

          const isDependencyMet = !!newDependencyValue;

          if (isDependencyMet) {
            this.myControl.enable({ emitEvent: false });
            this.isDisabled.next(false);
          } else {
            this.myControl.disable({ emitEvent: false });
            this.isDisabled.next(true);
            this.clearMapMarker();
            this.myControl.setValue(null, { emitEvent: false });
          }

          if (isDependencyMet) {

            const streetControlName = this.field.mapUpdateFields?.fullAddress;
            if (!streetControlName) return;

            const streetControl = this.formGroup.get(streetControlName);
            if (!streetControl) return;

            const streetValue = streetControl.value as GeocodingSuggestionDto;

            if (streetValue && typeof streetValue === 'object' && streetValue.context?.region) {

              const newRegionShortCode = (newDependencyValue as any).regionShortCode;
              const streetRegionCode = streetValue.context.region.region_code;

              if (newRegionShortCode && streetRegionCode && newRegionShortCode !== streetRegionCode) {
                streetControl.setValue(null, { emitEvent: true });
              }
            }
          }

        });
      } else {
        this.isDisabled.next(this.myControl.disabled);
      }
    } else {
      if (!this.myControl.disabled) {
        this.myControl.enable({ emitEvent: false });
        this.isDisabled.next(false);
      }
    }
  }

  ngAfterViewInit(): void {
    if (!environment.MAPBOX_TOKEN) {
      return;
    }

    const initialPosition = this.extractCoordinates(this.myControl?.value);
    const initialCenter: [number, number] = initialPosition
      ? [initialPosition.lng, initialPosition.lat]
      : [-47.9297, -15.7797];

    this.map = new Map({
      container: this.mapContainer.nativeElement,
      style: 'mapbox://styles/alefmemtav/cmgwspx9f000p01s380pt4sih',
      center: initialCenter,
      zoom: 12,
      accessToken: environment.MAPBOX_TOKEN,
      customAttribution: '© Wheres'
    });

    if (initialPosition) {
      this.updateMapPosition(initialPosition.lng, initialPosition.lat, false);
    }

    this.map.on('click', (e) => {
      if (this.isDisabled.value) return;
      const { lng, lat } = e.lngLat;
      this.reverseGeocode(lng, lat);
    });
    this.listenToAddressChanges();
  }

  ngOnDestroy(): void {
    this.map?.remove();
  }

  private listenToAddressChanges(): void {
    const addressControlName = this.field.mapUpdateFields?.fullAddress;
    if (!addressControlName) return;
    const addressControl = this.formGroup.get(addressControlName);
    if (!addressControl) return;

    addressControl.valueChanges.pipe(
      startWith(addressControl.value),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(value => {
      const coords = this.extractCoordinates(value);
      if (coords) {
        if (!this.isDisabled.value) {
          this.updateMapPosition(coords.lng, coords.lat, true);
        }
      } else {
        this.clearMapMarker();
      }
    });
  }

  private extractCoordinates(value: any): { lng: number; lat: number } | null {
    if (!value || typeof value !== 'object') {
      return null;
    }

    const lat = Number(value.latitude);
    const lng = Number(value.longitude);

    if (Number.isFinite(lat) && Number.isFinite(lng)) {
      return { lng, lat };
    }

    return null;
  }

  private updateMapPosition(lng: number, lat: number, flyTo: boolean = false): void {
    if (!this.map) return;
    this.zone.run(() => {
      if (flyTo) {
        this.map!.flyTo({ center: [lng, lat], zoom: 16 });
      }
      if (this.marker) {
        this.marker.setLngLat([lng, lat]);
      } else {
        this.marker = new Marker({
          element: createCartoonMarkerElement('LOCATION', {
            size: 54,
            title: 'Selected map location'
          }),
          anchor: 'bottom'
        }).setLngLat([lng, lat]).addTo(this.map!);
      }
    });
  }

  private clearMapMarker(): void {
    this.zone.run(() => {
      if (this.marker) {
        this.marker.remove();
        this.marker = undefined;
      }
    });
  }

  reverseGeocode(lng: number, lat: number) {
    const dataSource = this.field.dataSource as ReverseGeocodeDataSource;
    if (dataSource?.type !== 'reverse-geocode' || !dataSource.search) {
      return;
    }

    dataSource.search(lng, lat)
      .subscribe({
        next: (suggestions) => {
          this.zone.run(() => {
            if (!suggestions || suggestions.length === 0) {
              this.clearMapMarker();
              this.formGroup.patchValue({ street: null });
              return;
            }

            const bestResult = suggestions[0] as GeocodingSuggestionDto;

            const currentCountry = this.formGroup.get('country')?.value;
            const currentRegion = this.formGroup.get('region')?.value;

            const formCountryCodeAlpha3 = currentCountry?.countryCode;
            const formRegionShortCode = currentRegion?.regionShortCode;

            const newCountryCodeAlpha3 = bestResult.context?.country?.country_code_alpha_3;
            const newRegionCode = bestResult.context?.region?.region_code;

            const fieldsToReset: { [key: string]: any } = {};

            const countryMismatch = formCountryCodeAlpha3 && newCountryCodeAlpha3 && newCountryCodeAlpha3 !== formCountryCodeAlpha3;

            if (countryMismatch) {
              fieldsToReset['country'] = null;
              fieldsToReset['region'] = null;
            } else {

              const regionMismatch = formRegionShortCode && newRegionCode &&
                !newRegionCode.includes(formRegionShortCode) &&
                !formRegionShortCode.includes(newRegionCode);

              if (regionMismatch) {
                fieldsToReset['region'] = null;
              }
            }

            if (Object.keys(fieldsToReset).length > 0) {
              this.formGroup.patchValue(fieldsToReset);
            }

            setTimeout(() => {
              bestResult.longitude = lng;
              bestResult.latitude = lat;

              this.updateMapPosition(lng, lat);
              this.updateForm(bestResult);
            }, 0);

          });
        },
        error: () => {
          this.zone.run(() => {
          });
        }
      });
  }

  private updateForm(result: GeocodingSuggestionDto): void {
    const fieldMapping = this.field.mapUpdateFields;
    if (!fieldMapping) return;

    const valuesToPatch: { [key: string]: any } = {};

    if (fieldMapping.fullAddress) {
      const streetControlName = fieldMapping.fullAddress;
      valuesToPatch[streetControlName] = result;
    }

    if (Object.keys(valuesToPatch).length > 0) {
      this.formGroup.patchValue(valuesToPatch);
      Object.keys(valuesToPatch).forEach(controlName => {
        this.formGroup.get(controlName)?.markAsDirty();
      });
    }
  }
}
