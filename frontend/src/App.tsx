import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ThemeProvider } from './context/ThemeContext';
import { ErrorBoundary } from './components/shared/ErrorBoundary';
import { PrivateRoute } from './components/shared/PrivateRoute';
import { AppLayout } from './components/layout/AppLayout';
import { LoginPage } from './pages/auth/LoginPage';
import { RegisterPage } from './pages/auth/RegisterPage';
import { DashboardPage } from './pages/dashboard/DashboardPage';
import { TransactionListPage } from './pages/transactions/TransactionListPage';
import { AccountListPage } from './pages/accounts/AccountListPage';
import { CategoryListPage } from './pages/categories/CategoryListPage';
import { BudgetListPage } from './pages/budgets/BudgetListPage';
import { TransferListPage } from './pages/transfers/TransferListPage';
import { ExchangeRateListPage } from './pages/exchange-rates/ExchangeRateListPage';

export default function App() {
  return (
    <ErrorBoundary>
      <ThemeProvider>
        <AuthProvider>
          <BrowserRouter>
            <Routes>
              <Route path="/login" element={<LoginPage />} />
              <Route path="/register" element={<RegisterPage />} />
              <Route
                path="/"
                element={
                  <PrivateRoute>
                    <AppLayout>
                      <DashboardPage />
                    </AppLayout>
                  </PrivateRoute>
                }
              />
              <Route
                path="/transactions"
                element={
                  <PrivateRoute>
                    <AppLayout>
                      <TransactionListPage />
                    </AppLayout>
                  </PrivateRoute>
                }
              />
              <Route
                path="/accounts"
                element={
                  <PrivateRoute>
                    <AppLayout>
                      <AccountListPage />
                    </AppLayout>
                  </PrivateRoute>
                }
              />
              <Route
                path="/categories"
                element={
                  <PrivateRoute>
                    <AppLayout>
                      <CategoryListPage />
                    </AppLayout>
                  </PrivateRoute>
                }
              />
              <Route
                path="/budgets"
                element={
                  <PrivateRoute>
                    <AppLayout>
                      <BudgetListPage />
                    </AppLayout>
                  </PrivateRoute>
                }
              />
              <Route
                path="/transfers"
                element={
                  <PrivateRoute>
                    <AppLayout>
                      <TransferListPage />
                    </AppLayout>
                  </PrivateRoute>
                }
              />
              <Route
                path="/exchange-rates"
                element={
                  <PrivateRoute>
                    <AppLayout>
                      <ExchangeRateListPage />
                    </AppLayout>
                  </PrivateRoute>
                }
              />
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </BrowserRouter>
        </AuthProvider>
      </ThemeProvider>
    </ErrorBoundary>
  );
}
