export type AccountType = 'BANK_CARD' | 'ALIPAY' | 'WECHAT' | 'CASH' | 'OTHER';

export interface AccountResponse {
  id: number;
  name: string;
  accountType: AccountType;
  initialBalance: number;
  currency: string;
  deleted: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CreateAccountRequest {
  name: string;
  accountType: AccountType;
  initialBalance: number;
  currency?: string;
}

export interface UpdateAccountRequest {
  name: string;
  accountType: AccountType;
  initialBalance: number;
  currency?: string;
}
