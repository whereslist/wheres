import {ButtonThemeType} from "./button-config.model";

export const DEFAULT_THEME: ButtonThemeType = {};

export const DANGER_THEME: ButtonThemeType = {
  '--btn-text-color': '#D32F2F',
  '--btn-bg-hover-color': 'rgba(211, 47, 47, 0.1)',
  '--btn-font-weight': '500'
};

export const PRIMARY_THEME: ButtonThemeType = {
  '--btn-bg-color': '#1976D2',
  '--btn-text-color': '#FFFFFF',
  '--btn-bg-hover-color': '#1565C0'
};

export const GHOST_THEME: ButtonThemeType = {
  '--btn-bg-hover-override': 'transparent'
};

export const SUCCESS_THEME: ButtonThemeType = {
  '--btn-text-color': '#2E7D32',
  '--btn-bg-hover-color': 'rgba(46, 125, 50, 0.1)'
};
