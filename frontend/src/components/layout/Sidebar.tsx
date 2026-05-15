import { NavLink, useLocation } from 'react-router-dom';
import {
  LayoutDashboard,
  ArrowLeftRight,
  ArrowRightLeft,
  Wallet,
  Tag,
  PiggyBank,
  DollarSign,
  LogOut,
} from 'lucide-react';
import { useAuth } from '../../hooks/useAuth';
import { ThemeToggle } from '../shared/ThemeToggle';

const navItems = [
  { label: 'Dashboard', path: '/', icon: LayoutDashboard },
  { label: 'Transactions', path: '/transactions', icon: ArrowLeftRight },
  { label: 'Accounts', path: '/accounts', icon: Wallet },
  { label: 'Categories', path: '/categories', icon: Tag },
  { label: 'Budgets', path: '/budgets', icon: PiggyBank },
  { label: 'Transfers', path: '/transfers', icon: ArrowRightLeft },
  { label: 'Exchange Rates', path: '/exchange-rates', icon: DollarSign },
];

export function Sidebar() {
  const { state, logout } = useAuth();
  const location = useLocation();

  const isActive = (path: string) => {
    if (path === '/') return location.pathname === '/';
    return location.pathname.startsWith(path);
  };

  return (
    <aside className="hidden md:flex md:flex-col md:fixed md:inset-y-0 w-60 bg-gray-100 dark:bg-gray-900 border-r border-gray-200 dark:border-gray-700">
      <div className="flex flex-col h-full">
        <div className="px-4 py-6">
          <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100">
            Finance Tracker
          </h1>
        </div>

        <nav className="flex-1 px-3 space-y-1">
          {navItems.map((item) => {
            const active = isActive(item.path);
            return (
              <NavLink
                key={item.path}
                to={item.path}
                className={`h-11 px-4 flex items-center gap-3 rounded-md text-sm transition-colors ${
                  active
                    ? 'bg-blue-50 dark:bg-blue-900/50 text-blue-600 dark:text-blue-400 font-medium'
                    : 'text-gray-700 dark:text-gray-300 hover:bg-gray-200 dark:hover:bg-gray-800'
                }`}
              >
                <item.icon className="h-5 w-5" />
                {item.label}
              </NavLink>
            );
          })}
        </nav>

        <div className="px-3 py-4 border-t border-gray-200 dark:border-gray-700">
          <div className="flex items-center justify-between px-4">
            <ThemeToggle />
            <span className="text-sm text-gray-700 dark:text-gray-300 truncate">
              {state.user?.username ?? 'User'}
            </span>
            <button
              onClick={logout}
              className="text-gray-500 hover:text-gray-700 dark:text-gray-400 dark:hover:text-gray-200 transition-colors"
              aria-label="Logout"
            >
              <LogOut className="h-5 w-5" />
            </button>
          </div>
        </div>
      </div>
    </aside>
  );
}
