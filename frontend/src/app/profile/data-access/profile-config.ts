import {Panel} from "./profile-panel.enum";

export interface ProfileConfig {
  panels?: Panel[];
  showTabs?: boolean;
  extraHeaderContent?: any;
  showBackButton?: boolean;
  showFollowButton?: boolean;
  showIsOpen?:boolean;
  showCategory?: boolean;
}
