export interface DashboardResponse {
  totalBalanceAUD: string;
  balancesByCurrency: Record<string, string>;
  accountCount: number;
  monthlyIncome: string;
  monthlyExpense: string;
}
