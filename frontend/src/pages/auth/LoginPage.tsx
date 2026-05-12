import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { useNavigate, useLocation, Link } from 'react-router-dom';
import axios from 'axios';
import type { LoginRequest } from '../../types/auth';
import { useAuth } from '../../hooks/useAuth';
import { Button } from '../../components/shared/Button';
import { Input } from '../../components/shared/Input';

export function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<LoginRequest>();

  const onSubmit = async (data: LoginRequest) => {
    setServerError(null);
    try {
      await login(data);
      const redirectTo = (location.state as { from?: string })?.from;
      const safePath =
        redirectTo && redirectTo.startsWith('/') && !redirectTo.startsWith('//')
          ? redirectTo
          : '/';
      navigate(safePath, { replace: true });
    } catch (err) {
      if (axios.isAxiosError(err) && err.response?.status === 400) {
        const serverErrors = err.response.data?.errors;
        if (serverErrors) {
          Object.entries(serverErrors).forEach(([field, message]) => {
            setError(field as keyof LoginRequest, {
              message: message as string,
            });
          });
          return;
        }
      }
      setServerError('Invalid credentials');
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 px-4">
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6 w-full max-w-sm">
        <h1 className="text-xl font-semibold text-gray-900 mb-6">Sign In</h1>

        {serverError && (
          <p className="text-red-600 text-sm mb-4">{serverError}</p>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <Input
            id="username"
            label="Username"
            autoComplete="username"
            error={errors.username?.message}
            {...register('username', { required: 'Username is required' })}
          />

          <Input
            id="password"
            label="Password"
            type="password"
            autoComplete="current-password"
            error={errors.password?.message}
            {...register('password', { required: 'Password is required' })}
          />

          <Button type="submit" isLoading={isSubmitting} className="w-full">
            Sign In
          </Button>
        </form>

        <p className="text-sm text-gray-500 mt-4 text-center">
          Don&apos;t have an account?{' '}
          <Link to="/register" className="text-blue-600 hover:underline">
            Create Account
          </Link>
        </p>
      </div>
    </div>
  );
}
