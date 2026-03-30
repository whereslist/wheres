import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { CommunityApiService } from '../../data-access/community-api.service';
import { ChannelResponse } from '../../data-access/model/community.model';
import { NavigationService } from '../../../shared/data-access/navigation.service';

@Component({
  selector: 'app-community-channels-list',
  standalone: true,
  imports: [RouterLink, MatIconModule, TranslateModule],
  templateUrl: './community-channels-list.component.html',
  styleUrl: './community-channels-list.component.css'
})
export class CommunityChannelsListComponent implements OnInit {

  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly communityApi = inject(CommunityApiService);
  private readonly navigationService = inject(NavigationService);

  aliasName = '';
  channels = signal<ChannelResponse[]>([]);
  loading = signal(true);

  ngOnInit(): void {
    this.aliasName = this.route.snapshot.paramMap.get('aliasName') ?? '';
    if (!this.aliasName) return;
    this.loadChannels();
  }

  loadChannels(): void {
    this.loading.set(true);
    this.communityApi.getChannels(this.aliasName).subscribe({
      next: (channels) => {
        this.channels.set(channels);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  selectChannel(channelSlug: string): void {
    this.router.navigate(['/', this.aliasName, 'channels', channelSlug]);
  }

  goBack(): void {
    this.navigationService.back();
  }
}
