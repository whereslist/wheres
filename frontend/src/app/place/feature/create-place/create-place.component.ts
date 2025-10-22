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
        name: 'street',
        type: 'autocomplete',
        label: 'Rua',
        iconPrefix: 'place',
        appearance: 'fill',
        row: 'address-row',
        dependsOn: ['country', 'region'],
        disabled: true,
        dataSource: {
          type: 'remote-search',
          search: (query: string, dependencies?: { [key: string]: any }) => {
            const countryCodeAlpha2 = dependencies?.['country']?.countryCodeAlpha2;
            const regionCode = dependencies?.['region']?.regionCode;
            if (!countryCodeAlpha2) {
              return of([]);
            }
            if (!regionCode) {
              return of([]);
            }
            return this.geocodingService.forwardGeocoding(
              query,
              countryCodeAlpha2.toLowerCase(),
              regionCode.toLowerCase(),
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
              'street'
            )
        },
        mapUpdateFields: {
          fullAddress: 'street',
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
    return this.placeService.create(data as NewPlaceDto);
  };

  public onSuccess = () => {
    this._snackBar.open('Lugar criado com sucesso.', 'Ok');
    this.navigationService.navigate('/login');
  };

  public onError = () => {
    this._snackBar.open('Falha ao criar um lugar.', 'Fechar');
  };
}
