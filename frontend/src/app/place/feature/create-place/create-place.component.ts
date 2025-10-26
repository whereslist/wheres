import {Component, inject} from '@angular/core';
import {NewPlaceDto} from '../../data-access/new-place.dto';
import {PlaceService} from '../../data-access/place.service';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {MatSnackBar} from '@angular/material/snack-bar';
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Observable, of} from "rxjs";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {CategoryService} from "../../../category/data-access/category.service";
import {CountryService} from "../../../country/data-access/country.service";
import {GeocodingService} from "../../../geocoding/data-access/geocoding.service";
import {RegionService} from "../../../region/data-access/region.service";
import {NewAddressDto} from "../../../address/data-access/model/new-address.dto";

@Component({
  selector: 'app-create-place',
  imports: [
    DynamicPageComponent
  ],
  templateUrl: './create-place.component.html',
  styleUrl: './create-place.component.css'
})
export class CreatePlaceComponent {

  public readonly pageConfig: PageConfigModel = {
    type: 'details',
    title: 'Adicione um local, empresa ou organização',
    description: 'Preencha as informações para cadastrar um novo lugar.',
  };

  public readonly formConfig: FormConfigModel = {
    fields: [
      {
        name: 'name',
        type: 'text',
        label: 'Nome do lugar',
        hideLabel: true,
        appearance: 'fill',
        iconPrefix: 'home',
        validators: [
          {type: 'required'}
        ],
      },
      {
        name: 'description',
        type: 'text',
        label: 'Descrição (Opcional)',
        hideLabel: true,
        iconPrefix: 'description',
        appearance: 'fill'
      },
      {
        name: 'category',
        type: 'autocomplete',
        label: 'Categoria',
        iconPrefix: 'folder',
        appearance: 'fill',
        dataSource: {
          type: 'remote-search',
          search: (q: string) => this.categoryService.search(q)
        },
        trackBy: 'id',
        displayBy: 'name',
        validators: [
          {type: 'required'}
        ]
      },
      {
        name: 'country',
        type: 'autocomplete',
        label: 'País',
        iconPrefix: 'flag',
        appearance: 'fill',
        row: 'address-row',
        containerClass: 'field-container',
        dataSource: {
          type: 'remote',
          load: () => this.countryService.list()
        },
        trackBy: 'countryCode',
        displayBy: 'name',
        validators: [
          {type: 'required'}
        ]
      },
      {
        name: 'region',
        type: 'autocomplete',
        label: 'Estado',
        iconPrefix: 'map',
        appearance: 'fill',
        row: 'address-row',
        disabled: true,
        dependsOn: 'country',
        dataSource: {
          type: 'remote',
          load: (dependencies?: { [key: string]: any }) => {
            const country = dependencies?.['country'];
            if (!country || !country.countryCode) {
              return of([]);
            }
            return this.regionService.listByCountry(country.countryCode);
          }
        },
        trackBy: 'regionCode',
        displayBy: 'name',
        validators: [
          {type: 'required'}
        ]
      },
      {
        name: 'address',
        type: 'autocomplete',
        label: 'Endereço',
        iconPrefix: 'place',
        appearance: 'fill',
        row: 'address-row',
        dependsOn: ['country', 'region'],
        disabled: true,
        dataSource: {
          type: 'remote-search',
          search: (query: string, dependencies?: { [key: string]: any }) => {
            const countryCodeAlpha2 = dependencies?.['country']?.countryCodeAlpha2;
            const regionShortCode = dependencies?.['region']?.regionShortCode;
            if(!query) {
              return of([]);
            }
            if (!countryCodeAlpha2) {
              return of([]);
            }
            if (!regionShortCode) {
              return of([]);
            }
            return this.geocodingService.forwardGeocoding(
              query,
              countryCodeAlpha2.toLowerCase(),
              regionShortCode.toLowerCase(),
              'pt',
              'street',
            );
          }
        },
        trackBy: 'fullAddress',
        displayBy: 'fullAddress',
      },
      {
        name: 'locationPicker',
        type: 'map',
        label: 'Encontre no mapa',
        dependsOn: 'region',
        disabled: true,
        dataSource: {
          type: 'reverse-geocode',
          search: (lng: number, lat: number) =>
            this.geocodingService.reverseGeocoding(
              lng, lat,
              undefined,
              undefined,
              'country,region,postcode,district,place,locality,neighborhood,street,address'
            )
        },
        mapUpdateFields: {
          fullAddress: 'address',
          place: 'city',
        }
      },
      {
        name: 'isCommercial',
        type: 'checkbox',
        label: 'É comercial?',
        iconPrefix: 'storefront'
      },
      {
        name: 'isMobile',
        type: 'checkbox',
        label: 'É móvel?',
        iconPrefix: 'directions_bus'
      },
      {
        name: 'isNature',
        type: 'checkbox',
        label: 'É um lugar natural?',
        iconPrefix: 'park'
      },
      {
        name: 'isResidence',
        type: 'checkbox',
        label: 'É uma residência?',
        iconPrefix: 'house'
      },
      {
        name: 'isPublicSpace',
        type: 'checkbox',
        label: 'É público?',
        iconPrefix: 'location_city'
      }
    ]
  };

  private placeService = inject(PlaceService);
  private categoryService = inject(CategoryService);
  private geocodingService = inject(GeocodingService);
  private countryService = inject(CountryService);
  private regionService = inject(RegionService);
  private navigationService = inject(NavigationService);
  private _snackBar = inject(MatSnackBar);

  public saveData = (data: any): Observable<any> => {
    // Transforma o 'data' bruto do formulário no DTO esperado
    const placeDto: NewPlaceDto = this.transformFormData(data);
    console.log('DTO a ser enviado para o serviço:', placeDto);

    // Envia o DTO correto para o serviço
    return this.placeService.create(placeDto);
  };

  /**
   * 3. Adicione o método de transformação
   * Este método mapeia o JSON de exemplo para o NewPlaceDto
   */
  private transformFormData(data: any): NewPlaceDto {

    // O campo 'address' do formulário contém a sugestão do geocoding
    // (Vamos assumir que seu 'GeocodingSuggestionDto' foi atualizado
    // para incluir latitude e longitude, como mostra seu JSON de exemplo)
    const addressSuggestion = data.address;

    let newAddress: NewAddressDto | undefined = undefined;

    // Verifica se o usuário selecionou um endereço do autocomplete/mapa
    if (addressSuggestion && typeof addressSuggestion === 'object') {
      const context = addressSuggestion.context || {};

      newAddress = {
        // Coordenadas (do seu JSON de exemplo)
        latitude: addressSuggestion.latitude,
        longitude: addressSuggestion.longitude,

        // Dados do nível superior do formulário
        countryCode: data.country?.countryCode,
        regionCode: (data.region as any)?.regionCode, // 'region' está no seu JSON de exemplo

        // Dados da sugestão de endereço
        formattedAddress: addressSuggestion.fullAddress,
        streetName: addressSuggestion.name, // 'name' da feature de rua

        // Dados do 'context' da sugestão
        postalCode: context.postcode?.name,
        districtName: context.district?.name,
        cityName: context.place?.name, // Mapbox V6 usa 'place' para cidade
        localityName: context.locality?.name,
        neighborhoodName: context.neighborhood?.name
      };
    }

    // Monta o DTO final
    const newPlace: NewPlaceDto = {
      name: data.name,
      description: data.description,
      category: data.category, // 'category' já parece estar no formato correto
      address: newAddress,

      // Normaliza os booleans (converte "" ou null para false, e true para true)
      isCommercial: !!data.isCommercial,
      isMobile: !!data.isMobile,
      isNature: !!data.isNature,
      isResidence: !!data.isResidence,
      isPublicSpace: !!data.isPublicSpace
    };

    return newPlace;
  }

  public onSuccess = () => {
    this._snackBar.open('Lugar criado com sucesso.', 'Ok');
    this.navigationService.navigate('/login');
  };

  public onError = () => {
    this._snackBar.open('Falha ao criar um lugar.', 'Fechar');
  };
}
