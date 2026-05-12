import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { listAccounts } from '../../api/accounts';
import { listTransactions } from '../../api/transactions';
import { EmptyState } from '../../components/shared/EmptyState';
import { BalanceCard } from './BalanceCard';
import { MonthlySummaryCard } from './MonthlySummaryCard';
import { RecentTransactionsCard } from './RecentTransactionsCard';
import { TopCategoriesCard } from './TopCategoriesCard';
import { BudgetSummaryCard } from './BudgetSummaryCard';
import type { AccountResponse } from '../../types/account';
import type { TransactionResponse } from '../../types/transaction';

export function DashboardPage() {
  const navigate = useNavigate();
  const [accounts, setAccounts] = useState<AccountResponse[]>([]);
  const [monthlyTransactions, setMonthlyTransactions] = useState<TransactionResponse[]>([]);
  const [recentTransactions, setRecentTransactions] = useState<TransactionResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const now = new Date();
        const year = now.getFullYear();
        const month = String(now.getMonth() + 1).padStart(2, '0');
        const lastDay = new Date(year, now.getMonth() + 1, 0).getDate();
        const from = `${year}-${month}-01`;
        const to = `${year}-${month}-${String(lastDay).padStart(2, '0')}`;

        const [accountsRes, monthlyRes, recentRes] = await Promise.all([
          listAccounts({ size: 100 }),
          listTransactions({ from, to, size: 1000 }),
          listTransactions({ page: 0, size: 10, sort: 'date,desc' }),
        ]);

        setAccounts(accountsRes.content);
        setMonthlyTransactions(monthlyRes.content);
        setRecentTransactions(recentRes.content);
      } catch (err) {
        setError('Failed to load dashboard data');
        console.error(err);
      } finally {
        setIsLoading(false);
      }
    };

    fetchData();
  }, []);

  if (!isLoading && accounts.length === 0) {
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
        <BalanceCard accounts={accounts} isLoading={isLoading} />
        <MonthlySummaryCard transactions={monthlyTransactions} isLoading={isLoading} />
        <BudgetSummaryCard />
        <RecentTransactionsCard transactions={recentTransactions} isLoading={isLoading} />
        <TopCategoriesCard transactions={monthlyTransactions} isLoading={isLoading} />
      </div>
    </div>
  );
}