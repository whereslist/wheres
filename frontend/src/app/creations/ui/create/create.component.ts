import { Component, inject } from '@angular/core';
import { NavigationService } from "../../../shared/data-access/navigation.service";
import { MatIconModule } from "@angular/material/icon";

type Option = {
  value: string;
  title: string;
  desc: string;
  icon: string;
  color: string;
  disabled?: boolean;
};

@Component({
  selector: 'app-create',
  templateUrl: './create.component.html',
  imports: [MatIconModule],
  styleUrls: ['./create.component.css']
})
export class CreateComponent {
  private navigationService = inject(NavigationService);

  selected: string | null = null;

  options: Option[] = [
    { value: 'place', title: 'Lugar', desc: 'Comercial ou não comercial', icon: 'location_on', color: '#e74c3c' },
    { value: 'event', title: 'Evento', desc: 'Compartilhe sua agenda', icon: 'celebration', color: '#9b59b6' },
    { value: 'service', title: 'Serviço', desc: 'Ofereça suas habilidades', icon: 'star', color: '#f39c12' },
    { value: 'product', title: 'Produto', desc: 'Venda ou compartilhe itens', icon: 'shopping_bag', color: '#3498db', disabled: true },
    { value: 'activities', title: 'Atividades', desc: 'Esportes, hobbies, lazer', icon: 'directions_run', color: '#2ecc71', disabled: true },
    { value: 'announcement', title: 'Anúncio', desc: 'Ex: contrata-se, procura-se', icon: 'campaign', color: '#e67e22', disabled: true },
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
