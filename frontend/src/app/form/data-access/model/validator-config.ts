export interface ValidatorConfig {
  type: 'required' | 'email' | 'minLength' | 'maxLength' | 'pattern' | 'matchField' | 'passwordStrength';
  value?: any;
  message?: string;
  matchWith?: string;
}
