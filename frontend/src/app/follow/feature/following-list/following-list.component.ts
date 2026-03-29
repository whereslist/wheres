import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FollowingDTO } from "../../data-access/model/following.dto";
import { FollowService } from "../../data-access/follow.service";
import { CommonModule } from "@angular/common";
import { MatTabsModule } from "@angular/material/tabs";
import { MatIconModule } from "@angular/material/icon";
import { TranslateModule } from "@ngx-translate/core";
import { AvatarComponent } from "../../../core/ui/avatar/avatar.component";
import { NavigationService } from "../../../shared/data-access/navigation.service";

@Component({
  selector: 'app-following-list',
  imports: [
    CommonModule,
    MatTabsModule,
    MatIconModule,
    TranslateModule,
    AvatarComponent
  ],
  templateUrl: './following-list.component.html',
  styleUrl: './following-list.component.css'
})
export class FollowingListComponent implements OnInit {
  private followService = inject(FollowService);
  private navigationService = inject(NavigationService);

  private _following = signal<FollowingDTO[]>([]);

  people = computed(() => this._following().filter(i => i.type === 'PERSON'));
  places = computed(() => this._following().filter(i => i.type === 'PLACE'));
  communities = computed(() => this._following().filter(i => i.type === 'COMMUNITY'));

  ngOnInit() {
    this.loadData();
  }

  loadData() {
    this.followService.getFollowing().subscribe(list => this._following.set(list));
  }

  goToProfile(item: FollowingDTO) {
    this.navigationService.navigate(`${item.aliasName}`);
  }

  onUnfollow(item: FollowingDTO, event: Event) {
    event.stopPropagation();
    this.followService.unfollow(item.type, item.aliasName).subscribe({
      next: () => {
        this._following.update(list => list.filter(i => i.aliasName !== item.aliasName));
      }
    });
  }

  getBadgeIcon(type: string): string {
    switch (type) {
      case 'person':
        return 'person';
      case 'community':
        return 'hub';
      default:
        return 'place';
    }
  }

  getCategoryIcon(type: string): string {
    switch (type) {
      case 'person':
        return 'emoji_people';
      case 'community':
        return 'interests';
      default:
        return 'category';
    }
  }
}
