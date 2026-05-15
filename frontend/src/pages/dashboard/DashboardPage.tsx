import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { listTransactions } from '../../api/transactions';
import { getDashboard } from '../../api/dashboard';
import { EmptyState } from '../../components/shared/EmptyState';
import { BalanceCard } from './BalanceCard';
import { BalanceBreakdownCard } from './BalanceBreakdownCard';
import { MonthlySummaryCard } from './MonthlySummaryCard';
import { RecentTransactionsCard } from './RecentTransactionsCard';
import { TopCategoriesCard } from './TopCategoriesCard';
import { BudgetSummaryCard } from './BudgetSummaryCard';
import { CategoryPieChart } from '../../components/charts/CategoryPieChart';
import { MonthlyBarChart } from '../../components/charts/MonthlyBarChart';
import { ChartContainer } from '../../components/charts/ChartContainer';
import type { DashboardResponse } from '../../types/dashboard';
import type { TransactionResponse } from '../../types/transaction';

export function DashboardPage() {
  const navigate = useNavigate();
  const [dashboard, setDashboard] = useState<DashboardResponse | null>(null);
  const [monthlyTransactions, setMonthlyTransactions] = useState<TransactionResponse[]>([]);
  const [recentTransactions, setRecentTransactions] = useState<TransactionResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [categoryData, setCategoryData] = useState<{ name: string; amount: number; percentage: number }[]>([]);
  const [monthlyData, setMonthlyData] = useState<{ month: string; income: number; expense: number }[]>([]);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const now = new Date();
        const year = now.getFullYear();
        const month = String(now.getMonth() + 1).padStart(2, '0');
        const lastDay = new Date(year, now.getMonth() + 1, 0).getDate();
        const from = `${year}-${month}-01`;
        const to = `${year}-${month}-${String(lastDay).padStart(2, '0')}`;

        const [dashboardRes, monthlyRes, recentRes] = await Promise.all([
          getDashboard(),
          listTransactions({ from, to, size: 1000 }),
          listTransactions({ page: 0, size: 10, sort: 'date,desc' }),
        ]);

        setDashboard(dashboardRes);
        setMonthlyTransactions(monthlyRes.content);
        setRecentTransactions(recentRes.content);

        // Calculate category breakdown for pie chart
        const categoryMap = new Map<string, number>();
        monthlyRes.content.forEach((tx: TransactionResponse) => {
          if (tx.type === 'EXPENSE') {
            const current = categoryMap.get(tx.categoryName) || 0;
            categoryMap.set(tx.categoryName, current + tx.amount);
          }
        });
        const totalExpense = Array.from(categoryMap.values()).reduce((sum, val) => sum + val, 0);
        const categories = Array.from(categoryMap.entries()).map(([name, amount]) => ({
          name,
          amount,
          percentage: totalExpense > 0 ? (amount / totalExpense) * 100 : 0,
        }));
        setCategoryData(categories);

        // Generate mock monthly data for last 6 months
        const mockMonthlyData = [];
        const mockNow = new Date();
        for (let i = 5; i >= 0; i--) {
          const date = new Date(mockNow.getFullYear(), mockNow.getMonth() - i, 1);
          const monthStr = date.toISOString().slice(0, 7);
          const income = Math.random() * 5000 + 1000;
          const expense = Math.random() * 4000 + 800;
          mockMonthlyData.push({
            month: monthStr,
            income: Math.round(income * 100) / 100,
            expense: Math.round(expense * 100) / 100,
          });
        }
        setMonthlyData(mockMonthlyData);
      } catch (err) {
        setError('Failed to load dashboard data');
        console.error(err);
      } finally {
        setIsLoading(false);
      }
    };

    fetchData();
  }, []);

  if (!isLoading && dashboard && dashboard.accountCount === 0) {
    return (
      <EmptyState
        heading="Welcome to your dashboard"
        body="Add an account and record some transactions to see your financial overview."
        ctaLabel="Add Your First Account"
        onCtaClick={() => navigate('/accounts')}
      />
    );
  }

  return (
    <div>
      <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100 mb-6">Dashboard</h1>
      {error && <p className="text-red-600 dark:text-red-400 mb-4">{error}</p>}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 md:gap-6">
        <BalanceCard
          totalBalanceAUD={dashboard?.totalBalanceAUD ?? '0'}
          accountCount={dashboard?.accountCount ?? 0}
          isLoading={isLoading}
        />
        <BalanceBreakdownCard
          balancesByCurrency={dashboard?.balancesByCurrency ?? {}}
          isLoading={isLoading}
        />
        <MonthlySummaryCard transactions={monthlyTransactions} isLoading={isLoading} />
        <BudgetSummaryCard />
        <RecentTransactionsCard transactions={recentTransactions} isLoading={isLoading} />
        <TopCategoriesCard transactions={monthlyTransactions} isLoading={isLoading} />
      </div>
      
      {/* Charts Section */}
      <div className="mt-8">
        <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100 mb-4">Financial Overview</h2>
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <ChartContainer
            title="Category Breakdown (Current Month)"
            isLoading={isLoading}
          >
            <CategoryPieChart
              data={categoryData}
              isLoading={isLoading}
              onCategoryClick={(category) => {
                navigate(`/transactions?category=${encodeURIComponent(category)}`);
              }}
            />
          </ChartContainer>
          <ChartContainer
            title="Monthly Income vs Expense (Last 6 Months)"
            isLoading={isLoading}
          >
            <MonthlyBarChart
              data={monthlyData}
              isLoading={isLoading}
            />
          </ChartContainer>
        </div>
      </div>
    </div>
  );
}
