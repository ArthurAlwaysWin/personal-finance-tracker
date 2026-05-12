export interface BudgetResponse {
  id: number;
  categoryId: number;
  categoryName: string;
  yearMonth: string;  // "YYYY-MM"
  amount: number;     // BigDecimal serialized as number
  spent: number;
  remaining: number;
  progressPercentage: number;
}

export interface CreateBudgetRequest {
  categoryId: number;
  yearMonth: string;
  amount: number;
}

export interface UpdateBudgetRequest {
  amount: number;
}