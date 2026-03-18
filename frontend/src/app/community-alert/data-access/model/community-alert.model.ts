export type AlertCategory = 'LOST_AND_FOUND' | 'SECURITY' | 'URBAN' | 'EMERGENCY';

export type AlertStatus = 'ACTIVE' | 'EXPIRED' | 'DISMISSED';

export type VoteType = 'CONFIRM' | 'DISMISS';

export type CommunityAlertType =
  | 'LOST_PET' | 'FOUND_PET' | 'LOST_ITEM' | 'FOUND_ITEM' | 'STRAY_ANIMAL'
  | 'SECURITY_ALERT' | 'SUSPICIOUS_ACTIVITY' | 'THEFT_REPORT'
  | 'ROAD_BLOCKED' | 'POWER_OUTAGE' | 'WATER_OUTAGE' | 'HAZARD' | 'NOISE_COMPLAINT' | 'POTHOLE'
  | 'FIRE' | 'FLOOD' | 'ACCIDENT';

export interface CommunityAlertDto {
  id: string;
  slug: string;
  type: CommunityAlertType;
  category: AlertCategory;
  description: string | null;
  photoUrl: string | null;
  latitude: number;
  longitude: number;
  locationLabel: string | null;
  status: AlertStatus;
  confirmCount: number;
  dismissCount: number;
  expiresAt: string;
  createdAt: string;
  userVote: VoteType | null;
  isOwner: boolean;
}

export interface CreateCommunityAlertDto {
  type: CommunityAlertType;
  description?: string;
  photoUrl?: string;
  latitude: number;
  longitude: number;
  locationLabel?: string;
}

export interface UpdateCommunityAlertDto {
  description: string | null;
  locationLabel: string | null;
  latitude?: number | null;
  longitude?: number | null;
}
