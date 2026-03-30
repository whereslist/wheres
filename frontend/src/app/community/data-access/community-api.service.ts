import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import {
  ChannelResponse,
  CommunityCommentResponse,
  CommunityJoinRequest,
  CommunityMember,
  CommunityPostResponse,
  CommunityProfileResponse,
  CommunitySummary,
  CreateCommunityDto,
  MessageResponse,
  PageResponse,
  TopicResponse,
  UpdateCommunityDto
} from './model/community.model';
import { PageModel } from '../../shared/data-access/page.model';

@Injectable({ providedIn: 'root' })
export class CommunityApiService {

  private readonly url = environment.BASE_URL;
  private readonly http = inject(HttpClient);

  getByAliasName(aliasName: string): Observable<CommunityProfileResponse> {
    return this.http.get<CommunityProfileResponse>(`${this.url}/public/communities/${aliasName}`);
  }

  getMine(): Observable<CommunitySummary[]> {
    return this.http.get<CommunitySummary[]>(`${this.url}/communities/mine`);
  }

  create(dto: CreateCommunityDto): Observable<CommunityProfileResponse> {
    return this.http.post<CommunityProfileResponse>(`${this.url}/communities`, dto);
  }

  update(aliasName: string, dto: UpdateCommunityDto): Observable<CommunityProfileResponse> {
    return this.http.patch<CommunityProfileResponse>(`${this.url}/communities/${aliasName}`, dto);
  }

  join(aliasName: string): Observable<CommunityProfileResponse> {
    return this.http.post<CommunityProfileResponse>(`${this.url}/communities/${aliasName}/join`, {});
  }

  leave(aliasName: string): Observable<CommunityProfileResponse> {
    return this.http.delete<CommunityProfileResponse>(`${this.url}/communities/${aliasName}/leave`);
  }

  getPendingRequests(aliasName: string): Observable<CommunityJoinRequest[]> {
    return this.http.get<CommunityJoinRequest[]>(`${this.url}/communities/${aliasName}/requests`);
  }

  approveRequest(aliasName: string, memberId: string): Observable<void> {
    return this.http.post<void>(`${this.url}/communities/${aliasName}/requests/${memberId}/approve`, {});
  }

  rejectRequest(aliasName: string, memberId: string): Observable<void> {
    return this.http.post<void>(`${this.url}/communities/${aliasName}/requests/${memberId}/reject`, {});
  }

  // v2: Members
  getMembers(aliasName: string): Observable<CommunityMember[]> {
    return this.http.get<CommunityMember[]>(`${this.url}/public/communities/${aliasName}/members`);
  }

  getMembersPaged(aliasName: string, page = 0, size = 20): Observable<PageModel<CommunityMember>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageModel<CommunityMember>>(`${this.url}/public/communities/${aliasName}/members/page`, { params });
  }

  updateMemberRole(aliasName: string, memberId: string, role: string): Observable<void> {
    return this.http.patch<void>(`${this.url}/communities/${aliasName}/members/${memberId}/role`, { role });
  }

  removeMember(aliasName: string, memberId: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/communities/${aliasName}/members/${memberId}`);
  }

  // v2: Posts
  getPosts(aliasName: string, page = 0, size = 10): Observable<PageResponse<CommunityPostResponse>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<CommunityPostResponse>>(`${this.url}/public/communities/${aliasName}/posts`, { params });
  }

  createPost(aliasName: string, content: string): Observable<CommunityPostResponse> {
    return this.http.post<CommunityPostResponse>(`${this.url}/communities/${aliasName}/posts`, { content });
  }

  toggleReaction(postSlug: string): Observable<{ liked: boolean }> {
    return this.http.post<{ liked: boolean }>(`${this.url}/communities/posts/${postSlug}/react`, {});
  }

  togglePin(postSlug: string): Observable<{ pinned: boolean }> {
    return this.http.post<{ pinned: boolean }>(`${this.url}/communities/posts/${postSlug}/pin`, {});
  }

  // v2: Comments
  getComments(postSlug: string, page = 0, size = 20): Observable<PageResponse<CommunityCommentResponse>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<CommunityCommentResponse>>(`${this.url}/public/communities/posts/${postSlug}/comments`, { params });
  }

  createComment(postSlug: string, content: string): Observable<CommunityCommentResponse> {
    return this.http.post<CommunityCommentResponse>(`${this.url}/communities/posts/${postSlug}/comments`, { content });
  }

  deleteComment(commentId: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/communities/comments/${commentId}`);
  }

  // v3: Channels
  getChannels(aliasName: string): Observable<ChannelResponse[]> {
    return this.http.get<ChannelResponse[]>(`${this.url}/public/communities/${aliasName}/channels`);
  }

  createChannel(aliasName: string, name: string, description?: string): Observable<ChannelResponse> {
    return this.http.post<ChannelResponse>(`${this.url}/communities/${aliasName}/channels`, { name, description });
  }

  updateChannel(aliasName: string, channelSlug: string, name?: string, description?: string): Observable<ChannelResponse> {
    return this.http.patch<ChannelResponse>(`${this.url}/communities/${aliasName}/channels/${channelSlug}`, { name, description });
  }

  deleteChannel(aliasName: string, channelSlug: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/communities/${aliasName}/channels/${channelSlug}`);
  }

  // v3: Topics
  getTopics(channelSlug: string, page = 0, size = 20): Observable<PageResponse<TopicResponse>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<TopicResponse>>(`${this.url}/public/channels/${channelSlug}/topics`, { params });
  }

  createTopic(channelSlug: string, title: string): Observable<TopicResponse> {
    return this.http.post<TopicResponse>(`${this.url}/channels/${channelSlug}/topics`, { title });
  }

  togglePinTopic(topicSlug: string): Observable<{ pinned: boolean }> {
    return this.http.post<{ pinned: boolean }>(`${this.url}/topics/${topicSlug}/pin`, {});
  }

  // v3: Messages
  getMessages(topicSlug: string, page = 0, size = 50): Observable<PageResponse<MessageResponse>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<MessageResponse>>(`${this.url}/public/topics/${topicSlug}/messages`, { params });
  }

  createMessage(topicSlug: string, content: string): Observable<MessageResponse> {
    return this.http.post<MessageResponse>(`${this.url}/topics/${topicSlug}/messages`, { content });
  }

  deleteMessage(messageId: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/messages/${messageId}`);
  }
}
