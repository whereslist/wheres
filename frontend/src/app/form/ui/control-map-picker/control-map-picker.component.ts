import {AfterViewInit, Component, ElementRef, Input, OnDestroy, ViewChild} from '@angular/core';
import {FormGroup} from '@angular/forms';
import {Map, Marker} from 'mapbox-gl';
import {environment} from "../../../../environments/environment";
import {FormFieldModel} from "../../data-access/model/form-field.model"; // Importe Map e Marker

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

  map?: Map;
  marker?: Marker;

  ngAfterViewInit(): void {
    if (!environment.MAPBOX_TOKEN) {
      console.error('Mapbox Access Token não está configurado!');
      return;
    }

    this.map = new Map({
      container: this.mapContainer.nativeElement,
      style: 'mapbox://styles/mapbox/streets-v12', // Estilo do mapa
      center: [-47.9297, -15.7797], // Coordenadas de Brasília (Exemplo)
      zoom: 12,
      accessToken: environment.MAPBOX_TOKEN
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

      // Chama a geocodificação reversa
      this.reverseGeocode(lng, lat);
    });
  }

  ngOnDestroy(): void {
    // Limpa o mapa da memória
    this.map?.remove();
  }

  /**
   * Chama a API de Geocoding do Mapbox para transformar Coordenadas em Endereço.
   */
  async reverseGeocode(lng: number, lat: number) {
    const url = `https://api.mapbox.com/search/geocode/v6/reverse?longitude=${lng}&latitude=${lat}&access_token=${environment.MAPBOX_TOKEN}`;
    try {
      const response = await fetch(url);
      const data = await response.json();

      if (data.features && data.features.length > 0) {
        const bestResult = data.features[0];
        this.updateForm(bestResult);
      } else {
        console.warn('Nenhum endereço encontrado para essas coordenadas.');
      }
    } catch (error) {
      console.error('Erro no Geocoding Reverso:', error);
    }
  }

  /**
   * Atualiza os campos do formulário com os dados do endereço.
   */
  private updateForm(place: any): void {
    const fieldMapping = this.field.mapUpdateFields;
    if (!fieldMapping) return;

    // A estrutura V6 coloca tudo dentro de 'properties'
    const props = place.properties;
    const context = props?.context; // O contexto está dentro de properties

    if (!props || !context) {
      console.warn('Geocoding result has no properties or context.');
      return;
    }

    // Acessando os campos da V6 com segurança
    const address = props.full_address; // A v6 tem um campo 'full_address'
    const city = context.locality?.name; // Cidade
    const state = context.region?.name; // Estado
    const zipCode = context.postcode?.name; // CEP

    const valuesToPatch: { [key: string]: any } = {};

    // Mapeia os valores encontrados para os nomes dos campos do seu formulário
    if (fieldMapping.address && address) valuesToPatch[fieldMapping.address] = address;
    if (fieldMapping.city && city) valuesToPatch[fieldMapping.city] = city;
    if (fieldMapping.state && state) valuesToPatch[fieldMapping.state] = state;
    if (fieldMapping.zipCode && zipCode) valuesToPatch[fieldMapping.zipCode] = zipCode;

    if (Object.keys(valuesToPatch).length > 0) {
      console.log('Formulário atualizado com:', valuesToPatch);
      // Esta é a mágica que atualiza seu formulário!
      this.formGroup.patchValue(valuesToPatch);
    } else {
      console.warn('Nenhum detalhe de endereço encontrado para atualizar o formulário.');
    }
  }
}
