import { Component, inject } from '@angular/core';
import { NavigationService } from "../../../shared/data-access/navigation.service";
import { MatIconModule } from "@angular/material/icon";
import { TranslateModule, TranslateService } from "@ngx-translate/core";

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
  imports: [MatIconModule, TranslateModule],
  styleUrls: ['./create.component.css']
})
export class CreateComponent {
  private navigationService = inject(NavigationService);
  private translate = inject(TranslateService);

  selected: string | null = null;

  get options(): Option[] {
    return [
      { value: 'place', title: this.translate.instant('create.place'), desc: this.translate.instant('create.placeDesc'), icon: 'location_on', color: '#e74c3c' },
      { value: 'event', title: this.translate.instant('create.event'), desc: this.translate.instant('create.eventDesc'), icon: 'celebration', color: '#9b59b6' },
      { value: 'service', title: this.translate.instant('create.service'), desc: this.translate.instant('create.serviceDesc'), icon: 'star', color: '#f39c12' },
      { value: 'product', title: this.translate.instant('create.product'), desc: this.translate.instant('create.productDesc'), icon: 'storefront', color: '#3498db' },
      { value: 'activities', title: this.translate.instant('create.activities'), desc: this.translate.instant('create.activitiesDesc'), icon: 'directions_run', color: '#2ecc71', disabled: true },
      { value: 'announcement', title: this.translate.instant('create.announcement'), desc: this.translate.instant('create.announcementDesc'), icon: 'campaign', color: '#e67e22' },
    ];
  }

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
    } else if (this.selected == 'product') {
      this.navigationService.navigate('/create/item');
    } else if (this.selected == 'service') {
      this.navigationService.navigate('/create/service');
    } else if (this.selected == 'announcement') {
      this.navigationService.navigate('/create/announcement');
    }
  }

}
