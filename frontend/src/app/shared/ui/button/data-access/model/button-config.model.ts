export type ButtonThemeType = {
  [key: string]: string;
};

export type ButtonStyleType =
  | 'basic'
  | 'elevated'
  | 'filled'
  | 'tonal'
  | 'outlined'
  | 'icon'
  | 'fab'
  | 'mini-fab'
  | 'extended-fab';

export type ButtonAppearanceType = 'default' | 'pill';

interface BaseButtonConfigModel {
  text: string;
  icon?: string;
  appearance?: ButtonAppearanceType;
  iconFontSet?: string;
  color?: string;
  disabled?: boolean;
  style?: ButtonStyleType;
  theme?: ButtonThemeType;
  isCollapsed?: boolean;
  isMobile?: boolean;
  badge?: string;
  mustBeAuthenticated?: boolean;
}

export interface LinkButtonConfigModel extends BaseButtonConfigModel {
  type: 'link';
  link: string;
  linkUnderline?: boolean;
  exactLink?: boolean;
}

export interface ActionButtonConfigModel extends BaseButtonConfigModel {
  type: 'action';
  action: () => void;
}

export type ButtonConfigModel = LinkButtonConfigModel | ActionButtonConfigModel;
