export type ButtonTheme = {
  [key: string]: string;
};

export type ButtonStyle = 'basic' | 'flat' | 'stroked' | 'raised' | 'icon' | 'fab' | 'mini-fab';

export type ButtonAppearance = 'default' | 'pill';

interface BaseButtonConfig {
  text: string;
  icon?: string;
  appearance?: ButtonAppearance;
  iconFontSet?: string;
  style?: ButtonStyle;
  theme?: ButtonTheme;
  isCollapsed?: boolean;
  isMobile?: boolean;
  badge?: string;
  requiresAuth?: boolean;
}

export interface LinkButtonConfig extends BaseButtonConfig {
  type: 'link';
  link: string;
  exactLink?: boolean;
}

export interface ActionButtonConfig extends BaseButtonConfig {
  type: 'action';
  action: () => void;
}

export type ButtonConfig = LinkButtonConfig | ActionButtonConfig;
