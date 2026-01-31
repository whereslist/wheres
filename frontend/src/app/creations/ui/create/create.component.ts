import {Component, inject} from '@angular/core';
import {NavigationService} from "../../../shared/data-access/navigation.service";

type Option = {
  value: string;
  title: string;
  desc: string;
  icon: string;
  disabled?: boolean;
};

@Component({
  selector: 'app-create',
  templateUrl: './create.component.html',
  imports: [],
  styleUrls: ['./create.component.css']
})
export class CreateComponent {
  private navigationService = inject(NavigationService);

  selected: string | null = null;

  options: Option[] = [
    {value: 'place', title: 'Lugar', desc: 'Comercial ou não comercial', icon: '📍'},
    {value: 'event', title: 'Evento', desc: 'Compartilhe sua agenda', icon: '🎉'},
    {value: 'service', title: 'Serviço', desc: 'Ofereça suas habilidades', icon: '⭐'},
    {value: 'product', title: 'Produto', desc: 'Venda ou compartilhe itens', icon: '🛍️', disabled: true},
    {value: 'activities', title: 'Atividades', desc: 'Esportes, hobbies, lazer', icon: '🏃‍', disabled: true},
    {value: 'announcement', title: 'Anúncio', desc: 'Ex: contrata-se, procura-se', icon: '📢', disabled: true},
  ];

  selectOption(opt: Option) {
    if (opt.disabled) return;
    this.selected = opt.value;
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
