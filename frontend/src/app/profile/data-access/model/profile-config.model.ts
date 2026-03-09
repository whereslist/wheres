import { ProfileTooth } from "./profile-tooth.enum";

export interface ProfileConfigModel {
  panels?: ProfileTooth[];
  showTabs?: boolean;
  extraHeaderContent?: any;
  showBackButton?: boolean;
  showFollowButton?: boolean;
  showContact?: boolean;
  showReviews?: boolean;
  showPriceRange?: boolean;
  showAddress?: boolean;
  showIsOpen?: boolean;
  showStatus?: boolean;
  showOpeningHours?: boolean;
  showCategory?: boolean;
  showRatingSnippet?: boolean;
}
