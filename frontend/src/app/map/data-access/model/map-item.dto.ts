export type MapItemType = 'PLACE' | 'EVENT' | 'ACTIVITY' | 'ALERT';
export type MapTimeFilter = 'NOW' | 'TODAY' | 'THIS_WEEK';

export interface MapItemDto {
  slug: string;
  type: MapItemType;
  title: string;
  subtitle: string | null;
  thumbnailUrl: string | null;
  latitude: number;
  longitude: number;
  evidenceTag: string | null;
  evidenceDetail: string | null;
  alertType: string | null;
}
