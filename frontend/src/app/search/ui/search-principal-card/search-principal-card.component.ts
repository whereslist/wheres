import {Component, inject, Input} from '@angular/core';
import {DocumentResponse} from "../../data-access/model/document-response";
import {NavigationService} from "../../../shared/data-access/navigation.service";

@Component({
  selector: 'search-principal-card',
  standalone: true,
  imports: [],
  templateUrl: './search-principal-card.component.html',
  styleUrl: './search-principal-card.component.css'
})
export class SearchPrincipalCardComponent {

  @Input() result!: DocumentResponse | undefined;

  private navigationService = inject(NavigationService);


  onClick(): void {
    this.navigationService.navigate(this.result?.alias as string);
  }
}
