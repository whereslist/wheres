import { Component, effect, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { map, Observable } from 'rxjs';
import { DatePipe } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { FormsModule } from '@angular/forms';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { AnnouncementService } from '../../../announcement/data-access/announcement.service';
import { AnnouncementSummary } from '../../../announcement/data-access/model/announcement.model';
import { AnnouncementCardComponent } from '../../../announcement/ui/announcement-card/announcement-card.component';
import { ActivityService } from '../../../activity/data-access/activity.service';
import { ActivitySummary } from '../../../activity/data-access/model/activity.model';
import { CommunityApiService } from '../../../community/data-access/community-api.service';
import {
  ChannelResponse,
  CommunityCommentResponse,
  CommunityJoinRequest,
  CommunityMember,
  CommunityPostResponse,
  CommunityRole,
  TopicResponse,
} from '../../../community/data-access/model/community.model';
import { FeedService } from '../../../core/data-access/feed.service';
import { FeedItemDto } from '../../../core/data-access/model/feed-item.dto';
import { FeedItemCardComponent } from '../../../core/ui/feed-item-card/feed-item-card.component';
import { EventService } from '../../../event/data-access/event.service';
import { ProfileBodyComponent } from '../../ui/profile-body/profile-body.component';
import { ProfileNeckComponent } from '../../ui/profile-neck/profile-neck.component';
import { EventSummary } from '../../../event/data-access/model/event.model';
import { EventCardComponent } from '../../../event/ui/event-card/event-card.component';
import { ProfileConfigModel } from '../../data-access/model/profile-config.model';
import { ProfileData } from '../../data-access/model/profile-data';
import { ProfileTooth } from '../../data-access/model/profile-tooth.enum';
import { ProfileStateService } from '../../data-access/profile-state.service';
import { ProfileComponent } from '../../ui/profile/profile.component';
import { ProfilePanelLoaderComponent } from '../../ui/profile-panel-loader/profile-panel-loader.component';
import { PageModel } from '../../../shared/data-access/page.model';

@Component({
  selector: 'app-profile-community',
  imports: [
    ProfileComponent,
    ProfilePanelLoaderComponent,
    AnnouncementCardComponent,
    EventCardComponent,
    FeedItemCardComponent,
    ProfileBodyComponent,
    ProfileNeckComponent,
    RouterLink,
    TranslateModule,
    MatIconModule,
    DatePipe,
    FormsModule,
  ],
  templateUrl: './profile-community.component.html',
  styleUrl: './profile-community.component.css'
})
export class ProfileCommunityComponent implements OnInit {

  public profileState = inject(ProfileStateService);
  private readonly route = inject(ActivatedRoute);
  private readonly communityApi = inject(CommunityApiService);
  private readonly feedService = inject(FeedService);
  private readonly announcementService = inject(AnnouncementService);
  private readonly activityService = inject(ActivityService);
  private readonly eventService = inject(EventService);
  private readonly translate = inject(TranslateService);
  private readonly router = inject(Router);

  public readonly ProfileTooth = ProfileTooth;
  aliasName = '';
  isOwner = signal(false);
  isAdmin = signal(false);
  pendingRequests = signal<CommunityJoinRequest[]>([]);
  requestsLoading = signal(false);

  // v2: Posts
  posts = signal<CommunityPostResponse[]>([]);
  postsLoading = signal(false);
  postsPage = signal(0);
  postsHasMore = signal(true);
  newPostContent = signal('');

  // v2: Comments
  expandedPostSlug = signal<string | null>(null);
  comments = signal<CommunityCommentResponse[]>([]);
  commentsLoading = signal(false);
  newCommentContent = signal('');

  // v2: Feed
  feedItems = signal<FeedItemDto[]>([]);
  feedLoading = signal(false);
  feedPage = signal(0);
  feedHasMore = signal(true);

  // v2: Members
  members = signal<CommunityMember[]>([]);
  membersLoading = signal(false);

  // v3: Channels & Topics (messages live on their own page)
  channels = signal<ChannelResponse[]>([]);
  channelsLoading = signal(false);
  activeChannelSlug = signal<string | null>(null);
  topics = signal<TopicResponse[]>([]);
  topicsLoading = signal(false);
  newTopicTitle = signal('');

  profileConfig: ProfileConfigModel = {
    panels: [ProfileTooth.Channel, ProfileTooth.Activity, ProfileTooth.Announcement, ProfileTooth.Event, ProfileTooth.Member, ProfileTooth.Info],
    showTabs: true,
    showBackButton: true,
    showFollowButton: true,
    tagStyle: 'chip'
  };

  fetchData: ProfileData = {
    loadByAliasName: (aliasName: string) => this.communityApi.getByAliasName(aliasName).pipe(
      map(c => ({
        aliasName: c.aliasName,
        profile: c.profile,
        isFollowing: c.isFollowing,
        isFavorite: c.isFavorite,
        followersCount: c.followersCount,
        membersCount: c.membersCount,
        tags: c.tags,
        about: c.about,
        guidelines: c.guidelines,
        visibility: c.visibility,
        locationHint: c.locationHint,
        viewerMembershipStatus: c.viewerMembershipStatus,
        viewerRole: c.viewerRole,
        canViewContent: c.canViewContent,
        pendingRequestsCount: c.pendingRequestsCount,
        createdAt: c.createdAt,
      }))
    )
  };

  constructor() {
    effect(() => {
      const panel = this.profileState.activePanel();
      if (panel === ProfileTooth.Channel && this.channels().length === 0) {
        this.loadChannels();
      }
      if (panel === ProfileTooth.Member && this.members().length === 0) {
        this.loadMembers();
      }
    });
  }

  ngOnInit(): void {
    this.route.data.subscribe(data => {
      if (data['aliasType'] !== 'COMMUNITY') return;
      const aliasName = this.route.snapshot.paramMap.get('aliasName');
      if (!aliasName) return;
      this.aliasName = aliasName;
      this.profileState.setTargetType('COMMUNITY');
      this.profileState.loadProfile(aliasName, this.fetchData);
      this.checkOwnership(aliasName);
      this.loadMembers();
      this.loadFeed();
    });
  }

  private checkOwnership(aliasName: string): void {
    this.communityApi.getMine().subscribe({
      next: (communities) => {
        const isOwner = communities.some(community => community.aliasName === aliasName);
        this.isOwner.set(isOwner);
        this.profileState.setOwnerOverride(isOwner);
        if (isOwner) {
          this.loadPendingRequests(aliasName);
        } else {
          this.pendingRequests.set([]);
        }
      },
      error: () => {
        this.isOwner.set(false);
        this.profileState.setOwnerOverride(false);
        this.pendingRequests.set([]);
      }
    });
  }

  private loadPendingRequests(aliasName: string): void {
    this.requestsLoading.set(true);
    this.communityApi.getPendingRequests(aliasName).subscribe({
      next: (requests) => {
        this.pendingRequests.set(requests);
        this.requestsLoading.set(false);
      },
      error: () => {
        this.pendingRequests.set([]);
        this.requestsLoading.set(false);
      }
    });
  }

  fetchAnnouncementsFn = (page: number, size: number): Observable<PageModel<AnnouncementSummary>> =>
    this.announcementService.getByOwner(this.aliasName, page, size);

  fetchActivitiesFn = (page: number, size: number): Observable<PageModel<ActivitySummary>> =>
    this.activityService.getByOwner(this.aliasName, page, size);

  fetchEventsFn = (page: number, size: number): Observable<PageModel<EventSummary>> =>
    this.eventService.getByOwner(this.aliasName, page, size);

  visibilityLabel(): string {
    const visibility = this.profileState.data()?.visibility;
    if (!visibility) return '';
    return this.translate.instant(`community.visibility.${visibility}`);
  }

  canViewContent(): boolean {
    return this.profileState.data()?.canViewContent !== false;
  }

  isActiveMember(): boolean {
    return this.profileState.data()?.viewerMembershipStatus === 'ACTIVE';
  }

  membershipHint(): string {
    const status = this.profileState.data()?.viewerMembershipStatus;
    if (status === 'PENDING') {
      return this.translate.instant('community.membership.pendingHint');
    }
    return this.translate.instant('community.membership.lockedHint');
  }

  approveRequest(memberId: string): void {
    this.communityApi.approveRequest(this.aliasName, memberId).subscribe({
      next: () => {
        this.loadPendingRequests(this.aliasName);
        this.profileState.reloadProfile();
      }
    });
  }

  rejectRequest(memberId: string): void {
    this.communityApi.rejectRequest(this.aliasName, memberId).subscribe({
      next: () => {
        this.loadPendingRequests(this.aliasName);
        this.profileState.reloadProfile();
      }
    });
  }

  // v2: Feed
  loadFeed(): void {
    if (this.feedLoading()) return;
    this.feedLoading.set(true);
    this.feedService.getCommunityFeed(this.aliasName, this.feedPage(), 20).subscribe({
      next: (page) => {
        const current = this.feedPage() === 0 ? [] : this.feedItems();
        this.feedItems.set([...current, ...page.content]);
        this.feedHasMore.set(!page.last);
        this.feedLoading.set(false);
      },
      error: () => this.feedLoading.set(false)
    });
  }

  loadMoreFeed(): void {
    this.feedPage.update(p => p + 1);
    this.loadFeed();
  }

  // v2: Posts
  loadPosts(): void {
    if (this.postsLoading()) return;
    this.postsLoading.set(true);
    this.communityApi.getPosts(this.aliasName, this.postsPage(), 10).subscribe({
      next: (page) => {
        const current = this.postsPage() === 0 ? [] : this.posts();
        this.posts.set([...current, ...page.content]);
        this.postsHasMore.set(!page.last);
        this.postsLoading.set(false);
      },
      error: () => this.postsLoading.set(false)
    });
  }

  loadMorePosts(): void {
    this.postsPage.update(p => p + 1);
    this.loadPosts();
  }

  submitPost(): void {
    const content = this.newPostContent().trim();
    if (!content) return;
    this.communityApi.createPost(this.aliasName, content).subscribe({
      next: (post) => {
        this.posts.update(posts => [post, ...posts]);
        this.newPostContent.set('');
      }
    });
  }

  toggleReaction(post: CommunityPostResponse): void {
    this.communityApi.toggleReaction(post.slug).subscribe({
      next: (res) => {
        this.posts.update(posts => posts.map(p =>
          p.slug === post.slug
            ? { ...p, viewerReacted: res.liked, reactionCount: p.reactionCount + (res.liked ? 1 : -1) }
            : p
        ));
      }
    });
  }

  togglePin(post: CommunityPostResponse): void {
    this.communityApi.togglePin(post.slug).subscribe({
      next: (res) => {
        this.posts.update(posts => posts.map(p =>
          p.slug === post.slug ? { ...p, pinned: res.pinned } : p
        ));
      }
    });
  }

  // v2: Comments
  toggleComments(postSlug: string): void {
    if (this.expandedPostSlug() === postSlug) {
      this.expandedPostSlug.set(null);
      this.comments.set([]);
      return;
    }
    this.expandedPostSlug.set(postSlug);
    this.loadComments(postSlug);
  }

  loadComments(postSlug: string): void {
    this.commentsLoading.set(true);
    this.communityApi.getComments(postSlug).subscribe({
      next: (page) => {
        this.comments.set(page.content);
        this.commentsLoading.set(false);
      },
      error: () => this.commentsLoading.set(false)
    });
  }

  submitComment(postSlug: string): void {
    const content = this.newCommentContent().trim();
    if (!content) return;
    this.communityApi.createComment(postSlug, content).subscribe({
      next: (comment) => {
        this.comments.update(c => [...c, comment]);
        this.newCommentContent.set('');
        this.posts.update(posts => posts.map(p =>
          p.slug === postSlug ? { ...p, commentCount: p.commentCount + 1 } : p
        ));
      }
    });
  }

  deleteComment(commentId: string, postSlug: string): void {
    this.communityApi.deleteComment(commentId).subscribe({
      next: () => {
        this.comments.update(c => c.filter(x => x.id !== commentId));
        this.posts.update(posts => posts.map(p =>
          p.slug === postSlug ? { ...p, commentCount: p.commentCount - 1 } : p
        ));
      }
    });
  }

  // v2: Members
  loadMembers(): void {
    if (this.membersLoading()) return;
    this.membersLoading.set(true);
    this.communityApi.getMembers(this.aliasName).subscribe({
      next: (members) => {
        this.members.set(members);
        this.membersLoading.set(false);
      },
      error: () => this.membersLoading.set(false)
    });
  }

  updateMemberRole(memberId: string, role: CommunityRole): void {
    this.communityApi.updateMemberRole(this.aliasName, memberId, role).subscribe({
      next: () => this.loadMembers()
    });
  }

  removeMember(memberId: string): void {
    this.communityApi.removeMember(this.aliasName, memberId).subscribe({
      next: () => this.loadMembers()
    });
  }

  roleLabel(role: CommunityRole): string {
    return this.translate.instant(`community.roles.${role}`);
  }

  // v3: Channels
  loadChannels(): void {
    if (this.channelsLoading()) return;
    this.channelsLoading.set(true);
    this.communityApi.getChannels(this.aliasName).subscribe({
      next: (channels) => {
        this.channels.set(channels);
        this.channelsLoading.set(false);
      },
      error: () => this.channelsLoading.set(false)
    });
  }

  selectChannel(channelSlug: string): void {
    this.activeChannelSlug.set(channelSlug);
    this.topics.set([]);
    this.loadTopics(channelSlug);
  }

  backToChannels(): void {
    this.activeChannelSlug.set(null);
    this.topics.set([]);
  }

  createChannel(): void {
    const name = this.newTopicTitle().trim();
    if (!name) return;
    this.communityApi.createChannel(this.aliasName, name).subscribe({
      next: (ch) => {
        this.channels.update(chs => [...chs, ch]);
        this.newTopicTitle.set('');
      }
    });
  }

  deleteChannel(channelSlug: string): void {
    this.communityApi.deleteChannel(this.aliasName, channelSlug).subscribe({
      next: () => this.channels.update(chs => chs.filter(c => c.slug !== channelSlug))
    });
  }

  // v3: Topics
  loadTopics(channelSlug: string): void {
    this.topicsLoading.set(true);
    this.communityApi.getTopics(channelSlug).subscribe({
      next: (page) => {
        this.topics.set(page.content);
        this.topicsLoading.set(false);
      },
      error: () => this.topicsLoading.set(false)
    });
  }

  openTopic(topicSlug: string): void {
    const channelSlug = this.activeChannelSlug();
    if (!channelSlug) return;
    this.router.navigate(['/', this.aliasName, 'channels', channelSlug, topicSlug]);
  }

  submitTopic(): void {
    const title = this.newTopicTitle().trim();
    const channelSlug = this.activeChannelSlug();
    if (!title || !channelSlug) return;
    this.communityApi.createTopic(channelSlug, title).subscribe({
      next: (topic) => {
        this.topics.update(ts => [topic, ...ts]);
        this.newTopicTitle.set('');
      }
    });
  }

  togglePinTopic(topicSlug: string): void {
    this.communityApi.togglePinTopic(topicSlug).subscribe({
      next: (res) => {
        this.topics.update(ts => ts.map(t =>
          t.slug === topicSlug ? { ...t, pinned: res.pinned } : t
        ));
      }
    });
  }
}
