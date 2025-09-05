import {Component, inject} from '@angular/core';
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {ButtonComponent} from "../../../button/ui/button/button.component";

@Component({
  selector: 'app-create',
  templateUrl: './create.component.html',
  imports: [
    ButtonComponent
  ],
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
  }

  continue() {
    if (this.selected == 'place') {
      this.navigationService.navigate('create/place');
    } else if (this.selected == 'event') {
      this.navigationService.navigate('create/event');
    }
    // etc...
  }
}

