import {Component, inject, OnInit} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import {PlaceResponse} from 'src/app/places/data-access/place-response';
import {PlaceService} from 'src/app/places/data-access/place.service';
import {SelectionPlaceService} from '../../../places/data-access/selection-place.service';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {PageConfig} from "../../../shared/data-access/model/page-config";
import {FormConfig} from "../../../shared/data-access/model/form-config";

@Component({
  selector: 'places-edit',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './places-edit.component.html',
  styleUrl: './places-edit.component.css'
})
export class PlacesEditComponent implements OnInit {

  public formConfig!: FormConfig;
  public pageConfig!: PageConfig;

  placeResponse: PlaceResponse | null = null;

  private placeService = inject(PlaceService);
  private selectionPlaceService = inject(SelectionPlaceService);

  constructor(private route: ActivatedRoute) {
  }

  ngOnInit(): void {

    this.placeResponse = this.selectionPlaceService.getItem();

    if (!this.placeResponse) {
      this.route.paramMap.subscribe(params => {
        const placeId = params.get('id');
        if (placeId) {
          this.placeService.findById(placeId).subscribe(place => {
            console.log('place', place);
            this.placeResponse = place;
          });
        }
      });
    }

    this.pageConfig = {
      type: 'accordion',
      title: this.placeResponse?.name || 'Lugar',
      description: 'Edite o seu lugar.'
    };

    this.formConfig = {
      fields: [
        {
          name: 'name',
          type: 'text',
          label: 'Nome',
          appearance: 'outline',
          validators: [
            {type: 'required'}
          ],
          icon: 'edit',
          saveData: (data: any) => this.placeService.patchName({
            placeId: this.placeResponse?.id!,
            name: data
          }),
          fetchData: this.placeResponse?.name
        },
        {
          name: 'aliasName',
          type: 'text',
          label: 'Apelido',
          appearance: 'outline',
          validators: [
            {type: 'required'}
          ],
          textPrefix: '&',
          icon: 'edit',
          saveData: (data: any) => this.placeService.patchAliasName({
            placeId: this.placeResponse?.id!,
            aliasName: data
          }),
          fetchData: this.placeResponse?.alias.aliasName
        }
      ]
    };

  }

}
