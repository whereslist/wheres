import {Panel} from "./profile-panel.enum";

export interface ProfileConfig {
  panels?: Panel[];
  showTabs?: boolean;
  extraHeaderContent?: any;
  showBackButton?: boolean;
  showFollowButton?: boolean;
  showContact?: boolean;
  showReviews?: boolean;
  showPriceRange?: boolean;
  showAddress?: boolean;
  showIsOpen?: boolean;
  showOpeningHours?: boolean;
  showCategory?: boolean;
}
