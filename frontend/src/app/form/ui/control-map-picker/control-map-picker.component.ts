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
import {AbstractControl, FormGroup} from '@angular/forms';
import {Map, Marker} from 'mapbox-gl';
import {environment} from "../../../../environments/environment";
import {FormFieldModel, ReverseGeocodeDataSource} from "../../data-access/model/form-field.model";
import {GeocodingSuggestionDto} from "../../../geocoding/data-access/model/geocoding-suggestion.dto";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

import {CommonModule} from "@angular/common";
import {BehaviorSubject, startWith} from "rxjs";

@Component({
  selector: 'app-control-map-picker',
  standalone: true,
  imports: [CommonModule],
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

  // --- ngOnInit (LÓGICA PRINCIPAL ATUALIZADA) ---
  ngOnInit(): void {
    const control = this.formGroup.get(this.field.name);
    if (!control) {
      console.error(`MapPicker: Controle "${this.field.name}" não encontrado.`);
      return;
    }
    this.myControl = control;
    this.isDisabled.next(this.myControl.disabled);

    // dependencyName será 'region' (baseado no formConfig)
    const dependencyName = this.field.dependsOn
      ? (Array.isArray(this.field.dependsOn) ? this.field.dependsOn[0] : this.field.dependsOn)
      : null;

    if (dependencyName) {
      const dependencyControl = this.formGroup.get(dependencyName); // O controle 'region'
      if (dependencyControl) {

        dependencyControl.valueChanges.pipe(
          startWith(dependencyControl.value),
          takeUntilDestroyed(this.destroyRef)
        ).subscribe(newDependencyValue => { // 'newDependencyValue' é o DTO de "RJ" ou "Goiás", ou null

          const isDependencyMet = !!newDependencyValue;

          // --- 1. Lógica de Habilitar/Desabilitar (como antes) ---
          if (isDependencyMet) {
            this.myControl.enable({emitEvent: false});
            this.isDisabled.next(false);
          } else {
            // Se 'region' ficou nulo
            this.myControl.disable({emitEvent: false});
            this.isDisabled.next(true);
            this.clearMapMarker(); // Limpa o marcador
            this.myControl.setValue(null, {emitEvent: false}); // Limpa o valor do próprio mapa
          }

          // --- 2. INÍCIO DA NOVA LÓGICA DE VALIDAÇÃO (SEU REQUISITO) ---
          // Se a dependência ('region') foi preenchida (ex: "RJ")
          if (isDependencyMet) {

            // 2.1. Pegue o nome do controle 'street'
            const streetControlName = this.field.mapUpdateFields?.fullAddress;
            if (!streetControlName) return;

            // 2.2. Pegue o controle 'street' e seu valor (ex: o DTO de "Goiás")
            const streetControl = this.formGroup.get(streetControlName);
            if (!streetControl) return;

            const streetValue = streetControl.value as GeocodingSuggestionDto;

            // 2.3. Verifique se o 'street' tem um DTO
            if (streetValue && typeof streetValue === 'object' && streetValue.context?.region) {

              // 2.4. Compare os códigos de região
              // (newDependencyValue as any) é seguro pois sabemos que é o DTO de 'region'
              const newRegionCode = (newDependencyValue as any).regionCode; // "RJ"
              const streetRegionCode = streetValue.context.region.region_code; // "GO"

              if (newRegionCode && streetRegionCode && newRegionCode !== streetRegionCode) {
                // 2.5. Se forem diferentes, limpe o 'street'
                console.warn(`MapPicker validation: New region (${newRegionCode}) does not match street's region (${streetRegionCode}). Clearing street.`);

                // Dispara o 'setValue' com 'emitEvent: true'
                // Isso fará o 'listenToAddressChanges' ser acionado e limpar o marcador
                streetControl.setValue(null, {emitEvent: true});
              }
            }
          }
          // --- FIM DA NOVA LÓGICA DE VALIDAÇÃO ---

        });
      } else {
        console.warn(`MapPicker: Controle de dependência "${dependencyName}" não encontrado.`);
        this.isDisabled.next(this.myControl.disabled);
      }
    } else {
      if (!this.myControl.disabled) {
        this.myControl.enable({emitEvent: false});
        this.isDisabled.next(false);
      }
    }
  }

  // --- ngAfterViewInit (OK) ---
  ngAfterViewInit(): void {
    if (!environment.MAPBOX_TOKEN) {
      return;
    }

    this.map = new Map({
      container: this.mapContainer.nativeElement,
      style: 'mapbox://styles/alefmemtav/cmgwspx9f000p01s380pt4sih',
      center: [-47.9297, -15.7797],
      zoom: 12,
      accessToken: environment.MAPBOX_TOKEN,
      customAttribution: '© Wheres'
    });

    this.map.on('click', (e) => {
      if (this.isDisabled.value) return;
      const {lng, lat} = e.lngLat;
      this.reverseGeocode(lng, lat);
    });
    this.listenToAddressChanges();
  }

  ngOnDestroy(): void {
    this.map?.remove();
  }

  // --- listenToAddressChanges (Sincroniza Autocomplete -> Mapa - OK) ---
  private listenToAddressChanges(): void {
    const addressControlName = this.field.mapUpdateFields?.fullAddress;
    if (!addressControlName) return;
    const addressControl = this.formGroup.get(addressControlName);
    if (!addressControl) return;

    addressControl.valueChanges.pipe(
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(value => {
      if (typeof value === 'object' && value !== null && value.latitude && value.longitude) {
        // Objeto DTO (do Autocomplete ou do Mapa) tem lat/lng, atualiza o marcador
        if (!this.isDisabled.value) {
          this.updateMapPosition(value.longitude, value.latitude, true);
        }
      } else {
        // O 'street' foi limpo (seja pela 'region' nula OU pela nova validação)
        console.log('Street limpo (por dependência ou validação), removendo marcador.');
        this.clearMapMarker();
      }
    });
  }

  // --- updateMapPosition (Coloca o marcador - OK) ---
  private updateMapPosition(lng: number, lat: number, flyTo: boolean = false): void {
    if (!this.map) return;
    this.zone.run(() => {
      if (flyTo) {
        this.map!.flyTo({center: [lng, lat], zoom: 16});
      }
      if (this.marker) {
        this.marker.setLngLat([lng, lat]);
      } else {
        this.marker = new Marker().setLngLat([lng, lat]).addTo(this.map!);
      }
    });
  }

  // --- clearMapMarker (Remove o marcador - OK) ---
  private clearMapMarker(): void {
    this.zone.run(() => {
      if (this.marker) {
        this.marker.remove();
        this.marker = undefined;
      }
    });
  }

  // --- reverseGeocode (Sincroniza Mapa -> Autocomplete - OK) ---
  reverseGeocode(lng: number, lat: number) {
    const dataSource = this.field.dataSource as ReverseGeocodeDataSource;
    if (dataSource?.type !== 'reverse-geocode' || !dataSource.search) {
      console.warn('Nenhum "dataSource" do tipo "reverse-geocode" foi configurado para este mapa.');
      return;
    }

    dataSource.search(lng, lat)
      .subscribe({
        next: (suggestions) => {
          this.zone.run(() => {
            if (!suggestions || suggestions.length === 0) {
              console.warn('Nenhum endereço encontrado para essas coordenadas.');
              this.clearMapMarker();
              this.formGroup.patchValue({street: null}); // Limpa o street
              return;
            }

            const bestResult = suggestions[0] as GeocodingSuggestionDto;

            // --- Lógica de resetar Country/Region ao clicar fora (OK) ---
            const currentCountry = this.formGroup.get('country')?.value;
            const currentRegion = this.formGroup.get('region')?.value;

            const formCountryCode = currentCountry?.countryCode;
            const formRegionCode = currentRegion?.regionCode;

            const newCountryCode = bestResult.context?.country?.country_code_alpha_3;
            const newRegionCode = bestResult.context?.region?.region_code;

            const fieldsToReset: { [key: string]: any } = {};

            if (formCountryCode && newCountryCode && newCountryCode !== formCountryCode) {
              console.warn('Map click outside selected country. Resetting country and region.');
              fieldsToReset['country'] = null;
              fieldsToReset['region'] = null;
            } else if (formRegionCode && newRegionCode && newRegionCode !== formRegionCode) {
              console.warn('Map click outside selected region. Resetting region.');
              fieldsToReset['region'] = null;
            }

            if (Object.keys(fieldsToReset).length > 0) {
              this.formGroup.patchValue(fieldsToReset);
            }

            // --- Fim da lógica de reset ---

            // Agendamento para o próximo "tick" (OK)
            setTimeout(() => {
              bestResult.longitude = lng;
              bestResult.latitude = lat;

              this.updateMapPosition(lng, lat);
              this.updateForm(bestResult); // Atualiza o 'street'
            }, 0);

          });
        },
        error: (error) => {
          this.zone.run(() => {
            console.error('Erro no Geocoding Reverso (via dataSource):', error);
          });
        }
      });
  }

  // --- updateForm (Atualiza SÓ o 'street' - OK) ---
  private updateForm(result: GeocodingSuggestionDto): void {
    const fieldMapping = this.field.mapUpdateFields;
    if (!fieldMapping) return;

    const valuesToPatch: { [key: string]: any } = {};

    if (fieldMapping.fullAddress) {
      const streetControlName = fieldMapping.fullAddress;
      valuesToPatch[streetControlName] = result;
    }

    if (Object.keys(valuesToPatch).length > 0) {
      console.log('Formulário atualizado com:', valuesToPatch);
      this.formGroup.patchValue(valuesToPatch);
      Object.keys(valuesToPatch).forEach(controlName => {
        this.formGroup.get(controlName)?.markAsDirty();
      });
    } else {
      console.warn('Nenhum detalhe de endereço encontrado para atualizar o formulário.');
    }
  }
}
