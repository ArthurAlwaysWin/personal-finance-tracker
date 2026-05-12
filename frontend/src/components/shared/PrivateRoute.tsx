import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';
import { Skeleton } from './Skeleton';

interface PrivateRouteProps {
  children: React.ReactNode;
}

function isInternalPath(path: string): boolean {
  return path.startsWith('/') && !path.startsWith('//');
}

export function PrivateRoute({ children }: PrivateRouteProps) {
  const { state } = useAuth();
  const location = useLocation();

  if (state.isLoading) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <div className="flex flex-col gap-4 w-full max-w-sm px-4">
          <Skeleton variant="rect" className="h-8 w-48" />
          <Skeleton variant="rect" className="h-12 w-full" />
          <Skeleton variant="rect" className="h-12 w-full" />
        </div>
      </div>
    );
  }

  if (!state.isAuthenticated) {
    const from = isInternalPath(location.pathname)
      ? location.pathname + location.search
      : '/';
    return <Navigate to="/login" state={{ from }} replace />;
  }

  return <>{children}</>;
}
