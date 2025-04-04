import {Component, inject, OnInit} from '@angular/core';
import {PlaceResponse} from 'src/app/places/data-access/place-response';
import {PlaceService} from 'src/app/places/data-access/place.service';
import {SelectionPlaceService} from '../../../places/data-access/selection-place.service';
import {PageConfig} from "../../../shared/data-access/model/page-config";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {CategoryService} from "../../../categories/data-access/category.service";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {DynamicPageComponent} from "../../../shared/ui/dynamic-page/dynamic-page.component";

@Component({
  selector: 'places-edit',
  standalone: true,
  imports: [
    DynamicPageComponent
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
  private navigationService = inject(NavigationService);

  ngOnInit(): void {

    this.placeResponse = this.selectionPlaceService.getItem();

    if (!this.placeResponse) {
      this.navigationService.back();
    }

    this.pageConfig = {
      type: 'form',
      title: this.placeResponse?.name || '',
      description: 'Edite o seu lugar.'
    };

    this.formConfig = {
      type: 'accordion',
      fields: [
        {
          name: 'photoUrl',
          type: 'photo',
          label: 'Foto',
          saveData: (data: any) => this.placeService.uploadPhoto({
            aliasName: this.placeResponse?.aliasName,
            file: data
          }),
          fetchData: this.placeResponse?.photoUrl
        },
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
            aliasName: this.placeResponse?.aliasName,
            name: data
          }),
          fetchData: this.placeResponse?.name
        },
        {
          name: 'description',
          type: 'text',
          label: 'Descrição',
          appearance: 'outline',
          icon: 'edit',
          saveData: (data: any) => this.placeService.patchDescription({
            aliasName: this.placeResponse?.aliasName,
            description: data
          }),
          fetchData: this.placeResponse?.description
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
            aliasNameCurrent: this.placeResponse?.aliasName,
            aliasName: data
          }),
          fetchData: this.placeResponse?.aliasName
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
              fetchData: this.placeResponse?.isCommercial
            },
            {
              name: 'isMobile',
              type: 'checkbox',
              label: 'É um lugar móvel',
              fetchData: this.placeResponse?.isMobile
            },
            {
              name: 'isNature',
              type: 'checkbox',
              label: 'É um lugar natural',
              fetchData: this.placeResponse?.isNature
            },
            {
              name: 'isResidence',
              type: 'checkbox',
              label: 'É uma residência',
              fetchData: this.placeResponse?.isResidence
            },
            {
              name: 'isPublicSpace',
              type: 'checkbox',
              label: 'É um lugar público',
              fetchData: this.placeResponse?.isPublicSpace
            }
          ],
          saveData: (data: any) => this.placeService.patchFilter({
            aliasName: this.placeResponse?.aliasName,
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
            aliasName: this.placeResponse?.aliasName,
            ...data
          }),
          fetchData: this.placeResponse?.category
        },
      ]
    };
  }
}
