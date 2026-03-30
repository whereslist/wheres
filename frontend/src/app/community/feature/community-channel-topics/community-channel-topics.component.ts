import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { CommunityApiService } from '../../data-access/community-api.service';
import { ChannelResponse, TopicResponse } from '../../data-access/model/community.model';
import { NavigationService } from '../../../shared/data-access/navigation.service';

@Component({
  selector: 'app-community-channel-topics',
  standalone: true,
  imports: [RouterLink, MatIconModule, TranslateModule, DatePipe, FormsModule],
  templateUrl: './community-channel-topics.component.html',
  styleUrl: './community-channel-topics.component.css'
})
export class CommunityChannelTopicsComponent implements OnInit {

  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly communityApi = inject(CommunityApiService);
  private readonly navigationService = inject(NavigationService);

  aliasName = '';
  channelSlug = '';

  channel = signal<ChannelResponse | null>(null);
  topics = signal<TopicResponse[]>([]);
  topicsLoading = signal(true);
  hasMore = signal(false);
  currentPage = signal(0);
  isActiveMember = signal(false);
  newTopicTitle = signal('');

  ngOnInit(): void {
    this.aliasName = this.route.snapshot.paramMap.get('aliasName') ?? '';
    this.channelSlug = this.route.snapshot.paramMap.get('channelSlug') ?? '';
    if (!this.aliasName || !this.channelSlug) return;

    this.communityApi.getByAliasName(this.aliasName).subscribe({
      next: (c) => this.isActiveMember.set(c.viewerMembershipStatus === 'ACTIVE')
    });

    this.communityApi.getChannels(this.aliasName).subscribe({
      next: (channels) => {
        const ch = channels.find(c => c.slug === this.channelSlug);
        if (ch) this.channel.set(ch);
      }
    });

    this.loadTopics();
  }

  loadTopics(): void {
    this.topicsLoading.set(true);
    this.communityApi.getTopics(this.channelSlug, this.currentPage(), 20).subscribe({
      next: (page) => {
        if (this.currentPage() === 0) {
          this.topics.set(page.content);
        } else {
          this.topics.update(ts => [...ts, ...page.content]);
        }
        this.hasMore.set(!page.last);
        this.topicsLoading.set(false);
      },
      error: () => this.topicsLoading.set(false)
    });
  }

  loadMore(): void {
    this.currentPage.update(p => p + 1);
    this.loadTopics();
  }

  openTopic(topicSlug: string): void {
    this.router.navigate(['/', this.aliasName, 'channels', this.channelSlug, topicSlug]);
  }

  submitTopic(): void {
    const title = this.newTopicTitle().trim();
    if (!title) return;
    this.communityApi.createTopic(this.channelSlug, title).subscribe({
      next: (topic) => {
        this.topics.update(ts => [topic, ...ts]);
        this.newTopicTitle.set('');
      }
    });
  }

  togglePinTopic(topicSlug: string, event: Event): void {
    event.stopPropagation();
    this.communityApi.togglePinTopic(topicSlug).subscribe({
      next: (res) => {
        this.topics.update(ts => ts.map(t =>
          t.slug === topicSlug ? { ...t, pinned: res.pinned } : t
        ));
      }
    });
  }

  goBack(): void {
    this.navigationService.back();
  }
}
