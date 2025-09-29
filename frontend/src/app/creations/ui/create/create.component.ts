import {Component, inject} from '@angular/core';
import {NavigationService} from "../../../shared/data-access/navigation.service";

@Component({
  selector: 'app-create',
  templateUrl: './create.component.html',
  imports: [],
  styleUrls: ['./create.component.css']
})
export class CreateComponent {

  private navigationService = inject(NavigationService);

  selected: string | null = null;

  options = [
    {value: 'place', title: 'Lugar', desc: 'Comercial ou não comercial', icon: '📍'},
    {value: 'event', title: 'Evento', desc: 'Compartilhe sua agenda', icon: '🎉'},
    {value: 'service', title: 'Serviço', desc: 'Ofereça suas habilidades', icon: '⭐'},
    {value: 'product', title: 'Produto', desc: 'Venda ou compartilhe itens', icon: '🛍️'},
    {value: 'activities', title: 'Atividades', desc: 'Esportes, hobbies, lazer', icon: '🏃‍'},
    {value: 'announcement', title: 'Anúncio', desc: 'Ex: contrata-se, procura-se', icon: '📢'},
  ];

  selectOption(opt: any) {
    this.selected = opt;
    this.continue();
  }

  continue() {
    if (this.selected == 'place') {
      this.navigationService.navigate('create/place');
    } else if (this.selected == 'event') {
      this.navigationService.navigate('create/event');
    }
  }
}

