import {
  AfterViewInit,
  Component,
  DestroyRef,
  ElementRef,
  inject,
  Input,
  NgZone,
  OnDestroy,
  ViewChild
} from '@angular/core';
import {FormGroup} from '@angular/forms';
import {Map, Marker} from 'mapbox-gl';
import {environment} from "../../../../environments/environment";
import {FormFieldModel, ReverseGeocodeDataSource} from "../../data-access/model/form-field.model";
import {GeocodingSuggestionDto} from "../../../geocoding/data-access/model/geocoding-suggestion.dto";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

@Component({
  selector: 'app-control-map-picker',
  standalone: true,
  imports: [],
  templateUrl: './control-map-picker.component.html',
  styleUrl: './control-map-picker.component.css'
})
export class ControlMapPickerComponent implements AfterViewInit, OnDestroy {

  @Input() formGroup!: FormGroup;
  @Input() field!: FormFieldModel;

  @ViewChild('map') mapContainer!: ElementRef;
  private zone = inject(NgZone);
  private destroyRef = inject(DestroyRef);
  map?: Map;
  marker?: Marker;

  ngAfterViewInit(): void {
    if (!environment.MAPBOX_TOKEN) {
      console.error('Mapbox Access Token não está configurado!');
      return;
    }

    this.map = new Map({
      container: this.mapContainer.nativeElement,
      style: 'mapbox://styles/alefmemtav/cmgwspx9f000p01s380pt4sih', // Estilo do mapa
      center: [-47.9297, -15.7797], // Coordenadas de Brasília (Exemplo)
      zoom: 12,
      accessToken: environment.MAPBOX_TOKEN,
      customAttribution: '© Wheres'
    });

    // Adiciona o listener de clique
    this.map.on('click', (e) => {
      const {lng, lat} = e.lngLat;

      // Adiciona/move o marcador
      if (this.marker) {
        this.marker.setLngLat([lng, lat]);
      } else {
        this.marker = new Marker().setLngLat([lng, lat]).addTo(this.map!);
      }
      this.updateMapPosition(lng, lat);
      this.reverseGeocode(lng, lat);
    });
    this.listenToAddressChanges();
  }

  ngOnDestroy(): void {
    // Limpa o mapa da memória
    this.map?.remove();
  }

  /**
   * "Escuta" as mudanças no campo de endereço (autocomplete) e atualiza o mapa.
   */
  private listenToAddressChanges(): void {
    // Pega o nome do campo de endereço (ex: 'street')
    const addressControlName = this.field.mapUpdateFields?.fullAddress;

    if (!addressControlName) {
      console.warn('MapPicker: Nenhum campo "fullAddress" definido em mapUpdateFields para escutar.');
      return;
    }

    const addressControl = this.formGroup.get(addressControlName);
    if (!addressControl) {
      console.warn(`MapPicker: Controle "${addressControlName}" não encontrado no FormGroup.`);
      return;
    }

    // Escuta as mudanças de valor
    addressControl.valueChanges.pipe(
      takeUntilDestroyed(this.destroyRef) // Gerencia o unsubscribe automaticamente
    ).subscribe(value => {
      // O 'displayFn' do autocomplete faz com que o valor seja um objeto
      // A string do 'reverseGeocode' não tem 'latitude'
      if (typeof value === 'object' && value !== null && value.latitude && value.longitude) {
        // Encontramos um objeto DTO com coordenadas!
        console.log('Autocomplete mudou, atualizando mapa:', value);
        this.updateMapPosition(value.longitude, value.latitude, true); // Passa 'true' para não re-chamar o reverseGeocode
      }
    });
  }

  /**
   * (NOVA FUNÇÃO) Centraliza a lógica de mover o marcador e o mapa.
   */
  private updateMapPosition(lng: number, lat: number, flyTo: boolean = false): void {
    if (!this.map) return;

    if (flyTo) {
      // 'flyTo' dá uma animação suave
      this.map.flyTo({center: [lng, lat], zoom: 16});
    }

    if (this.marker) {
      this.marker.setLngLat([lng, lat]);
    } else {
      this.marker = new Marker().setLngLat([lng, lat]).addTo(this.map);
    }
  }

  /**
   * Chama a API de Geocoding do Mapbox para transformar Coordenadas em Endereço.
   */
  reverseGeocode(lng: number, lat: number) {

    // Verifica se o dataSource do tipo correto foi fornecido
    const dataSource = this.field.dataSource as ReverseGeocodeDataSource;
    if (dataSource?.type !== 'reverse-geocode' || !dataSource.search) {
      console.warn('Nenhum "dataSource" do tipo "reverse-geocode" foi configurado para este mapa.');
      return;
    }

    dataSource.search(lng, lat)
      .subscribe({
        next: (suggestions) => {
          // 3. ENVOLVA A ATUALIZAÇÃO NO zone.run()
          // Isso força o Angular a rodar a detecção de mudanças
          this.zone.run(() => {
            if (suggestions && suggestions.length > 0) {
              const bestResult = suggestions[0] as GeocodingSuggestionDto;
              this.updateForm(bestResult);
            } else {
              console.warn('Nenhum endereço encontrado para essas coordenadas.');
            }
          });
        },
        error: (error) => {
          // Também é uma boa prática rodar o erro na zona
          this.zone.run(() => {
            console.error('Erro no Geocoding Reverso (via dataSource):', error);
          });
        }
      });
  }

  /**
   * Atualiza os campos do formulário com os dados do endereço.
   */
  private updateForm(result: GeocodingSuggestionDto): void {
    const fieldMapping = this.field.mapUpdateFields;
    if (!fieldMapping) return;

    const context = result.context;
    console.log('DTO de Geocoding:', result);

    if (!context) {
      console.warn('DTO de Geocoding não tem "context".');
      return;
    }

    const fullAddress = result.fullAddress;
    const street = context.street?.name;
    const place = context.place?.name;
    const region = context.region?.name;
    const postcode = context.postcode?.name;

    const valuesToPatch: { [key: string]: any } = {};

    if (fieldMapping.fullAddress && fullAddress) valuesToPatch[fieldMapping.fullAddress] = fullAddress;
    if (fieldMapping.street && street) valuesToPatch[fieldMapping.street] = street;
    if (fieldMapping.place && place) valuesToPatch[fieldMapping.place] = place;
    if (fieldMapping.region && region) valuesToPatch[fieldMapping.region] = region;
    if (fieldMapping.postcode && postcode) valuesToPatch[fieldMapping.postcode] = postcode;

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
