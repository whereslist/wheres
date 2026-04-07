import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NavigationService } from "../../../shared/data-access/navigation.service";
import { MatIconModule } from "@angular/material/icon";
import { TranslateModule, TranslateService } from "@ngx-translate/core";
import { ServiceProviderApiService } from "../../../service-provider/data-access/service-provider-api.service";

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
  imports: [MatIconModule, TranslateModule, RouterLink],
  styleUrls: ['./create.component.css']
})
export class CreateComponent implements OnInit {
  private navigationService = inject(NavigationService);
  private translate = inject(TranslateService);
  private serviceProviderApi = inject(ServiceProviderApiService);

  selected: string | null = null;
  hasServiceProviderProfile = signal<boolean>(false);

  ngOnInit(): void {
    this.serviceProviderApi.getMe().subscribe({
      next: (profile) => this.hasServiceProviderProfile.set(!!profile),
      error: () => this.hasServiceProviderProfile.set(false),
    });
  }

  get options(): Option[] {
    return [
      { value: 'place', title: this.translate.instant('create.place'), desc: this.translate.instant('create.placeDesc'), icon: 'location_on', color: '#e74c3c' },
      { value: 'event', title: this.translate.instant('create.event'), desc: this.translate.instant('create.eventDesc'), icon: 'event', color: '#9b59b6' },
      { value: 'service', title: this.translate.instant('create.service'), desc: this.translate.instant('create.serviceDesc'), icon: 'room_service', color: '#f39c12' },
      { value: 'product', title: this.translate.instant('create.product'), desc: this.translate.instant('create.productDesc'), icon: 'storefront', color: '#3498db' },
      { value: 'activities', title: this.translate.instant('create.activities'), desc: this.translate.instant('create.activitiesDesc'), icon: 'local_activity', color: '#2ecc71' },
      { value: 'announcement', title: this.translate.instant('create.announcement'), desc: this.translate.instant('create.announcementDesc'), icon: 'campaign', color: '#e67e22' },
      { value: 'community', title: this.translate.instant('create.community'), desc: this.translate.instant('create.communityDesc'), icon: 'hub', color: '#c98121' },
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
    } else if (this.selected == 'community') {
      this.navigationService.navigate('create/community');
    } else if (this.selected == 'event') {
      this.navigationService.navigate('create/event');
    } else if (this.selected == 'product') {
      this.navigationService.navigate('/create/item');
    } else if (this.selected == 'service') {
      this.navigationService.navigate('/create/service');
    } else if (this.selected == 'announcement') {
      this.navigationService.navigate('/create/announcement');
    } else if (this.selected == 'activities') {
      this.navigationService.navigate('/create/activity');
    }
  }

}
