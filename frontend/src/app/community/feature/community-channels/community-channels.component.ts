import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { CommunityApiService } from '../../data-access/community-api.service';
import {
  ChannelResponse,
  MessageResponse,
  TopicResponse
} from '../../data-access/model/community.model';

@Component({
  selector: 'app-community-channels',
  imports: [RouterLink, TranslateModule, MatIconModule, DatePipe, FormsModule],
  templateUrl: './community-channels.component.html',
  styleUrl: './community-channels.component.css'
})
export class CommunityChannelsComponent implements OnInit {

  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly communityApi = inject(CommunityApiService);

  aliasName = '';
  channelSlug = '';
  topicSlug = '';

  channel = signal<ChannelResponse | null>(null);
  topic = signal<TopicResponse | null>(null);
  messages = signal<MessageResponse[]>([]);
  messagesLoading = signal(true);
  newMessageContent = signal('');
  isActiveMember = signal(false);

  // Sibling topics for quick navigation
  siblingTopics = signal<TopicResponse[]>([]);
  showSiblings = signal(false);

  ngOnInit(): void {
    this.aliasName = this.route.snapshot.paramMap.get('aliasName') ?? '';
    this.channelSlug = this.route.snapshot.paramMap.get('channelSlug') ?? '';
    this.topicSlug = this.route.snapshot.paramMap.get('topicSlug') ?? '';

    if (!this.aliasName || !this.channelSlug || !this.topicSlug) return;

    // Load community to check membership
    this.communityApi.getByAliasName(this.aliasName).subscribe({
      next: (c) => this.isActiveMember.set(c.viewerMembershipStatus === 'ACTIVE')
    });

    // Load channel info
    this.communityApi.getChannels(this.aliasName).subscribe({
      next: (channels) => {
        const ch = channels.find(c => c.slug === this.channelSlug);
        if (ch) this.channel.set(ch);
      }
    });

    // Load topic info + siblings
    this.communityApi.getTopics(this.channelSlug).subscribe({
      next: (page) => {
        const t = page.content.find(t => t.slug === this.topicSlug);
        if (t) this.topic.set(t);
        this.siblingTopics.set(page.content.filter(t => t.slug !== this.topicSlug));
      }
    });

    this.loadMessages();
  }

  loadMessages(): void {
    this.messagesLoading.set(true);
    this.communityApi.getMessages(this.topicSlug).subscribe({
      next: (page) => {
        this.messages.set(page.content);
        this.messagesLoading.set(false);
        this.scrollToBottom();
      },
      error: () => this.messagesLoading.set(false)
    });
  }

  submitMessage(): void {
    const content = this.newMessageContent().trim();
    if (!content) return;
    this.communityApi.createMessage(this.topicSlug, content).subscribe({
      next: (msg) => {
        this.messages.update(ms => [...ms, msg]);
        this.newMessageContent.set('');
        this.scrollToBottom();
      }
    });
  }

  deleteMessage(messageId: string): void {
    this.communityApi.deleteMessage(messageId).subscribe({
      next: () => this.messages.update(ms => ms.filter(m => m.id !== messageId))
    });
  }

  goBackToChannel(): void {
    this.router.navigate(['/', this.aliasName]);
  }

  navigateToTopic(slug: string): void {
    this.router.navigate(['/', this.aliasName, 'channels', this.channelSlug, slug]);
  }

  private scrollToBottom(): void {
    setTimeout(() => {
      const el = document.querySelector('.thread-messages');
      if (el) el.scrollTop = el.scrollHeight;
    }, 50);
  }
}
