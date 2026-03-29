export type CommunityVisibility = 'PUBLIC' | 'PRIVATE' | 'REQUEST_TO_JOIN';
export type CommunityMemberStatus = 'ACTIVE' | 'PENDING' | 'REJECTED' | 'BANNED';
export type CommunityRole = 'OWNER' | 'ADMIN' | 'MODERATOR' | 'MEMBER';

export interface CommunityProfileResponse {
  aliasName: string;
  profile: {
    name: string;
    description: string | null;
    photoUrl: string | null;
  };
  about: string | null;
  guidelines: string | null;
  locationHint: string | null;
  visibility: CommunityVisibility;
  tags: string[];
  isFollowing: boolean;
  isFavorite: boolean;
  followersCount: number;
  membersCount: number;
  viewerMembershipStatus: CommunityMemberStatus | null;
  viewerRole: CommunityRole | null;
  canViewContent: boolean;
  pendingRequestsCount: number;
  createdAt: string;
}

export interface CommunitySummary {
  aliasName: string;
  name: string;
  photoUrl: string | null;
  visibility: CommunityVisibility;
}

export interface CommunityJoinRequest {
  memberId: string;
  aliasName: string | null;
  name: string;
  photoUrl: string | null;
  requestedAt: string;
}

export interface CreateCommunityDto {
  aliasName: string;
  name: string;
  description?: string;
  about?: string;
  guidelines?: string;
  locationHint?: string;
  visibility: CommunityVisibility;
  tags?: string[];
}

export interface UpdateCommunityDto {
  aliasName?: string;
  name?: string;
  description?: string;
  about?: string;
  guidelines?: string;
  locationHint?: string;
  visibility?: CommunityVisibility;
  tags?: string[];
}

export interface CommunityMember {
  memberId: string;
  aliasName: string | null;
  name: string;
  photoUrl: string | null;
  role: CommunityRole;
  status: CommunityMemberStatus;
  joinedAt: string;
}

export interface CommunityPostResponse {
  slug: string;
  authorAliasName: string;
  authorAliasType: string;
  authorPhotoUrl: string | null;
  content: string;
  pinned: boolean;
  commentCount: number;
  reactionCount: number;
  viewerReacted: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CommunityCommentResponse {
  id: string;
  ownerAliasName: string;
  ownerAliasType: string;
  ownerPhotoUrl: string | null;
  content: string;
  createdAt: string;
}

// v3: Channels, Topics, Messages
export interface ChannelResponse {
  slug: string;
  name: string;
  description: string | null;
  position: number;
  isDefault: boolean;
  topicCount: number;
  createdAt: string;
}

export interface TopicResponse {
  slug: string;
  title: string;
  authorAliasName: string;
  authorPhotoUrl: string | null;
  pinned: boolean;
  messageCount: number;
  lastActivityAt: string;
  createdAt: string;
}

export interface MessageResponse {
  id: string;
  authorAliasName: string;
  authorPhotoUrl: string | null;
  content: string;
  createdAt: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  last: boolean;
}
