export interface ValidatorConfig {
  type: 'required' | 'requiredTrue' | 'email' | 'minLength' | 'maxLength' | 'pattern' | 'matchField' | 'passwordStrength';
  value?: any;
  message?: string;
  matchWith?: string;
}
