import { NavLink, useLocation } from 'react-router-dom';
import {
  LayoutDashboard,
  ArrowLeftRight,
  ArrowRightLeft,
  Wallet,
  Tag,
  PiggyBank,
  DollarSign,
} from 'lucide-react';

const tabs = [
  { label: 'Dashboard', path: '/', icon: LayoutDashboard },
  { label: 'Transactions', path: '/transactions', icon: ArrowLeftRight },
  { label: 'Accounts', path: '/accounts', icon: Wallet },
  { label: 'Categories', path: '/categories', icon: Tag },
  { label: 'Budgets', path: '/budgets', icon: PiggyBank },
  { label: 'Transfers', path: '/transfers', icon: ArrowRightLeft },
  { label: 'Rates', path: '/exchange-rates', icon: DollarSign },
];

export function BottomTabBar() {
  const location = useLocation();

  const isActive = (path: string) => {
    if (path === '/') return location.pathname === '/';
    return location.pathname.startsWith(path);
  };

  return (
    <nav className="fixed bottom-0 left-0 right-0 h-14 bg-white dark:bg-gray-900 border-t border-gray-200 dark:border-gray-700 z-40 flex md:hidden pb-[env(safe-area-inset-bottom)]">
      {tabs.map((tab) => {
        const active = isActive(tab.path);
        return (
          <NavLink
            key={tab.path}
            to={tab.path}
            className="flex-1 flex flex-col items-center justify-center gap-0.5"
          >
            <tab.icon
              className={`h-6 w-6 ${active ? 'text-blue-600 dark:text-blue-400' : 'text-gray-500 dark:text-gray-400'}`}
            />
            <span
              className={`text-[10px] ${active ? 'text-blue-600 dark:text-blue-400' : 'text-gray-500 dark:text-gray-400'}`}
            >
              {tab.label}
            </span>
          </NavLink>
        );
      })}
    </nav>
  );
}
