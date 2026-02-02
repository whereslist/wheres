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
    type: 'stepper',
    title: 'Adicionar lugar',
    description: 'Preencha as informações em etapas para cadastrar um novo lugar.',
    steps: [
      {
        stepNumber: 0,
        title: 'Identidade',
        description: 'Nome e categoria do lugar',
        icon: 'badge'
      },
      {
        stepNumber: 1,
        title: 'Localização',
        description: 'Endereço e posição no mapa',
        icon: 'place'
      },
      {
        stepNumber: 2,
        title: 'Detalhes',
        description: 'Descrição e características',
        icon: 'description'
      }
    ]
  };

  public readonly formConfig: FormConfigModel = {
    fields: [
      // Step 0: Identidade
      {
        name: 'name',
        type: 'text',
        label: 'Nome do lugar',
        appearance: 'fill',
        iconPrefix: 'home',
        step: 0,
        validators: [
          {type: 'required'}
        ],
        hintText: 'Ex: Padaria do João, Praça Central'
      },
      {
        name: 'category',
        type: 'autocomplete',
        label: 'Categoria',
        iconPrefix: 'folder',
        appearance: 'fill',
        step: 0,
        dataSource: {
          type: 'remote-search',
          search: (q: string) => this.categoryService.search(q)
        },
        trackBy: 'id',
        displayBy: 'name',
        validators: [
          {type: 'required'}
        ],
        hintText: 'Selecione a categoria que melhor descreve o lugar'
      },
      // Step 1: Localização
      {
        name: 'country',
        type: 'autocomplete',
        label: 'País',
        iconPrefix: 'flag',
        appearance: 'fill',
        row: 'address-row',
        containerClass: 'field-container',
        step: 1,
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
        step: 1,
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
        trackBy: 'regionShortCode',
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
        dependsOn: ['country', 'region'],
        disabled: true,
        step: 1,
        dataSource: {
          type: 'remote-search',
          search: (query: string, dependencies?: { [key: string]: any }) => {
            const countryCodeAlpha2 = dependencies?.['country']?.countryCodeAlpha2;
            const regionShortCode = dependencies?.['region']?.regionShortCode;
            if (!query) {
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
              'street',
            );
          }
        },
        trackBy: 'fullAddress',
        displayBy: 'fullAddress',
        hintText: 'Digite o endereço para buscar'
      },
      {
        name: 'locationPicker',
        type: 'map',
        label: 'Encontre no mapa',
        dependsOn: 'region',
        disabled: true,
        step: 1,
        dataSource: {
          type: 'reverse-geocode',
          search: (lng: number, lat: number) =>
            this.geocodingService.reverseGeocoding(
              lng, lat,
              undefined,
              'country,region,postcode,district,place,locality,neighborhood,street,address'
            )
        },
        mapUpdateFields: {
          fullAddress: 'address',
          place: 'city',
        }
      },
      // Step 2: Detalhes
      {
        name: 'description',
        type: 'textarea',
        label: 'Descrição (Opcional)',
        iconPrefix: 'description',
        appearance: 'fill',
        step: 2,
        rows: 4,
        hintText: 'Descreva o lugar com detalhes que ajudem outras pessoas'
      },
      {
        name: 'isCommercial',
        type: 'checkbox',
        label: 'É comercial?',
        iconPrefix: 'storefront',
        step: 2
      },
      {
        name: 'isMobile',
        type: 'checkbox',
        label: 'É móvel?',
        iconPrefix: 'directions_bus',
        step: 2
      },
      {
        name: 'isNature',
        type: 'checkbox',
        label: 'É um lugar natural?',
        iconPrefix: 'park',
        step: 2
      },
      {
        name: 'isResidence',
        type: 'checkbox',
        label: 'É uma residência?',
        iconPrefix: 'house',
        step: 2
      },
      {
        name: 'isPublicSpace',
        type: 'checkbox',
        label: 'É público?',
        iconPrefix: 'location_city',
        step: 2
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
    const placeDto: NewPlaceDto = this.transformFormData(data);
    return this.placeService.create(placeDto);
  };

  private transformFormData(data: any): NewPlaceDto {
    const addressSuggestion = data.address;
    let streetName = '';
    if(addressSuggestion?.featureType === 'street') {
      streetName = addressSuggestion.name;
    }
    let newAddress: NewAddressDto | undefined = undefined;
    if (addressSuggestion && typeof addressSuggestion === 'object') {
      const context = addressSuggestion.context || {};
      newAddress = {
        latitude: addressSuggestion.latitude,
        longitude: addressSuggestion.longitude,
        countryCode: data.country?.countryCode,
        regionCode: data.region?.regiontCode,
        formattedAddress: addressSuggestion.fullAddress,
        streetName: streetName,
        postalCode: context.postcode?.name,
        districtName: context.district?.name,
        cityName: context.place?.name,
        localityName: context.locality?.name,
        neighborhoodName: context.neighborhood?.name
      };
    }

    return {
      name: data.name,
      description: data.description,
      category: data.category,
      address: newAddress,
      isCommercial: !!data.isCommercial,
      isMobile: !!data.isMobile,
      isNature: !!data.isNature,
      isResidence: !!data.isResidence,
      isPublicSpace: !!data.isPublicSpace
    };
  }

  public onSuccess = () => {
    this._snackBar.open('Lugar criado com sucesso.', 'Ok');
    this.navigationService.navigate('/feed');
  };

  public onError = () => {
    this._snackBar.open('Falha ao criar um lugar.', 'Fechar');
  };
}
