import {Component, inject} from '@angular/core';
import {NewPlaceDto} from '../../data-access/new-place.dto';
import {PlaceService} from '../../data-access/place.service';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {MatSnackBar} from '@angular/material/snack-bar';
import {PageConfig} from "../../../page/data-access/model/page-config";
import {FormConfig} from "../../../form/data-access/model/form-config";
import {Observable} from "rxjs";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {AddressService} from "../../../address/data-access/address.service";

@Component({
  selector: 'app-create-place',
  imports: [
    DynamicPageComponent
  ],
  templateUrl: './create-place.component.html',
  styleUrl: './create-place.component.css'
})
export class CreatePlaceComponent {

  public readonly pageConfig: PageConfig = {
    type: 'details',
    title: 'Crie um lugar',
    description: 'Crie um lugar.'
  };

  public readonly formConfig: FormConfig = {
    fields: [
      {
        name: 'name',
        type: 'text',
        label: 'Nome',
        appearance: 'fill',
        validators: [
          {type: 'required'}
        ],
      },
      {
        name: 'description',
        type: 'text',
        label: 'Descrição',
        appearance: 'fill',
        validators: [
          {type: 'required'}
        ]
      },
      {
        name: 'address',
        type: 'autocomplete',
        label: 'Endereço',
        appearance: 'fill',
        dataSource: {
          type: 'search',
          search: (q: string) => this.addressService.search(q, 'BR', 'pt', 'neighborhood,street,address')
        },
        trackBy: 'fullAddress',
        displayBy: 'fullAddress',
        validators: [
          {type: 'required'}
        ]
      }
    ]
  };

  private placeService = inject(PlaceService);
  private addressService = inject(AddressService);
  private navigationService = inject(NavigationService);
  private _snackBar = inject(MatSnackBar);

  public saveData = (data: any): Observable<any> => {
    return this.placeService.create(data as NewPlaceDto);
  };

  onSuccess = () => {
    this._snackBar.open('Lugar criado com sucesso.', 'Ok');
    this.navigationService.navigate('/login');
  };

  onError = () => {
    this._snackBar.open('Falha ao criar um lugar.', 'Fechar');
  };
}
