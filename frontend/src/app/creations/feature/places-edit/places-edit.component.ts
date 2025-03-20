import {Component, inject, OnInit} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import {PlaceResponse} from 'src/app/places/data-access/place-response';
import {PlaceService} from 'src/app/places/data-access/place.service';
import {SelectionPlaceService} from '../../../places/data-access/selection-place.service';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {PageConfig} from "../../../shared/data-access/model/page-config";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {CategoryService} from "../../../categories/data-access/category.service";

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
  public placeResponse: PlaceResponse | null = null;

  private placeService = inject(PlaceService);
  private categoryService = inject(CategoryService);
  private selectionPlaceService = inject(SelectionPlaceService);

  constructor(private route: ActivatedRoute) {
  }

  ngOnInit(): void {

    this.placeResponse = this.selectionPlaceService.getItem();

    if (!this.placeResponse) {
      this.route.paramMap.subscribe(params => {
        const param = params.get('id');
        if (param) {
          this.placeService.findByAliasName(param).subscribe(place => {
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
        },
        {
          name: 'characteristics',
          type: 'checkbox',
          label: 'Características',
          fields: [
            {
              name: 'isCommercial',
              type: 'checkbox',
              label: 'É um lugar comercial',
              fetchData: this.placeResponse?.commercial
            },
            {
              name: 'isMobile',
              type: 'checkbox',
              label: 'É um lugar móvel',
              fetchData: this.placeResponse?.mobile
            },
            {
              name: 'isNature',
              type: 'checkbox',
              label: 'É um lugar natural',
              fetchData: this.placeResponse?.nature
            },
            {
              name: 'isResidence',
              type: 'checkbox',
              label: 'É uma residência',
              fetchData: this.placeResponse?.residence
            },
            {
              name: 'isPublicSpace',
              type: 'checkbox',
              label: 'É um lugar público',
              fetchData: this.placeResponse?.publicSpace
            }
          ],
          saveData: (data: any) => this.placeService.patchFilter({
            placeId: this.placeResponse?.id!,
            ...data
          })
        },
        {
          name: 'categoryId',
          type: 'autocomplete',
          label: 'Categoria',
          placeholder: 'Selecione uma categoria*',
          items: () => this.categoryService.list(),
          appearance: 'outline',
          validators: [
            {type: 'required'}
          ],
          saveData: (data: any) => this.placeService.patchCategory({
            placeId: this.placeResponse?.id!,
            ...data
          }),
          fetchData: this.placeResponse?.category
        },
      ]
    };
  }
}
