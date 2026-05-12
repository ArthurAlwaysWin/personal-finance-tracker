import type { ReactNode } from 'react';
import { Sidebar } from './Sidebar';
import { BottomTabBar } from './BottomTabBar';

interface AppLayoutProps {
  children: ReactNode;
}

export function AppLayout({ children }: AppLayoutProps) {
  return (
    <div className="min-h-screen bg-gray-50">
      <Sidebar />
      <main className="flex-1 min-h-screen bg-gray-50 md:ml-60 pb-14 md:pb-0">
        <div className="p-4 md:p-8">{children}</div>
      </main>
      <BottomTabBar />
    </div>
  );
}
