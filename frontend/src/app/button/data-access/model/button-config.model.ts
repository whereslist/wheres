export type ButtonTheme = {
  [key: string]: string;
};

export type ButtonStyle =
  | 'basic'
  | 'elevated'
  | 'filled'
  | 'tonal'
  | 'outlined'
  | 'icon'
  | 'fab'
  | 'mini-fab'
  | 'extended-fab';

export type ButtonAppearance = 'default' | 'pill';

interface BaseButtonConfig {
  text: string;
  icon?: string;
  appearance?: ButtonAppearance;
  iconFontSet?: string;
  color?: string;
  disabled?: boolean;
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
  linkUnderline?: boolean;
  exactLink?: boolean;
}

export interface ActionButtonConfig extends BaseButtonConfig {
  type: 'action';
  action: () => void;
}

export type ButtonConfigModel = LinkButtonConfig | ActionButtonConfig;
