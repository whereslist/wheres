import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { CommunityApiService } from '../../data-access/community-api.service';
import { CommunityMember } from '../../data-access/model/community.model';
import { ListingPageBase } from '../../../profile/ui/listing-page/listing-page.base';

@Component({
  selector: 'app-community-members-page',
  standalone: true,
  imports: [CommonModule, RouterLink, MatIconModule, TranslateModule],
  templateUrl: './community-members-page.component.html',
  styleUrls: ['../../../profile/ui/listing-page/listing-page.base.css', './community-members-page.component.css']
})
export class CommunityMembersPageComponent extends ListingPageBase<CommunityMember> {

  private communityApi = inject(CommunityApiService);
  aliasName = '';

  protected override fetchItems(page: number, size: number, _sort: string) {
    return this.communityApi.getMembersPaged(this.aliasName, page, size);
  }

  protected override handleParams(params: any): void {
    this.aliasName = params['aliasName'];
  }

  protected override isReadyToLoad(): boolean {
    return !!this.aliasName && this.aliasName.length > 0;
  }

  roleLabel(role: string): string {
    return role.charAt(0) + role.slice(1).toLowerCase();
  }
}
