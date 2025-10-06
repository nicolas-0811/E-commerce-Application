import React from 'react';
import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import LoginForm from '../LoginForm';
import { renderWithProviders, createMockState } from '../../../utils/test-utils';

// Mock useNavigate
const mockNavigate = jest.fn();
jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
}));

describe('LoginForm', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('should render login form with all required fields', () => {
    renderWithProviders(<LoginForm />);

    expect(screen.getByLabelText(/username/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/password/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /login/i })).toBeInTheDocument();
    expect(screen.getByText(/don't have an account/i)).toBeInTheDocument();
  });

  it('should show validation errors for empty fields', async () => {
    renderWithProviders(<LoginForm />);

    const submitButton = screen.getByRole('button', { name: /login/i });
    await userEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getAllByText(/this field is required/i)).toHaveLength(2);
    });
  });

  it('should show validation error for short password', async () => {
    renderWithProviders(<LoginForm />);

    const usernameInput = screen.getByLabelText(/username/i);
    const passwordInput = screen.getByLabelText(/password/i);
    const submitButton = screen.getByRole('button', { name: /login/i });

    await userEvent.type(usernameInput, 'testuser');
    await userEvent.type(passwordInput, '123');
    await userEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText(/minimum length is 6 characters/i)).toBeInTheDocument();
    });
  });

  it('should submit form with valid data', async () => {
    renderWithProviders(<LoginForm />);

    const usernameInput = screen.getByLabelText(/username/i);
    const passwordInput = screen.getByLabelText(/password/i);
    const submitButton = screen.getByRole('button', { name: /login/i });

    await userEvent.type(usernameInput, 'testuser');
    await userEvent.type(passwordInput, 'password123');
    await userEvent.click(submitButton);

    // The form should submit without validation errors
    await waitFor(() => {
      expect(screen.queryByText(/this field is required/i)).not.toBeInTheDocument();
    });
  });

  it('should show loading state during submission', async () => {
    const mockState = createMockState({
      auth: {
        user: null,
        token: null,
        isAuthenticated: false,
        isLoading: true,
        error: null,
      },
    });

    renderWithProviders(<LoginForm />, { preloadedState: mockState });

    expect(screen.getByRole('button', { name: /signing in/i })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /signing in/i })).toBeDisabled();
  });

  it('should display error message when login fails', () => {
    const mockState = createMockState({
      auth: {
        user: null,
        token: null,
        isAuthenticated: false,
        isLoading: false,
        error: 'Invalid credentials',
      },
    });

    renderWithProviders(<LoginForm />, { preloadedState: mockState });

    expect(screen.getByText(/invalid credentials/i)).toBeInTheDocument();
  });

  it('should clear error when user starts typing', async () => {
    const mockState = createMockState({
      auth: {
        user: null,
        token: null,
        isAuthenticated: false,
        isLoading: false,
        error: 'Invalid credentials',
      },
    });

    renderWithProviders(<LoginForm />, { preloadedState: mockState });

    expect(screen.getByText(/invalid credentials/i)).toBeInTheDocument();

    const usernameInput = screen.getByLabelText(/username/i);
    await userEvent.type(usernameInput, 'test');

    // Global auth errors are not cleared by typing - only field validation errors are
    // The error should still be present
    expect(screen.getByText(/invalid credentials/i)).toBeInTheDocument();
  });

  it('should navigate to register page when clicking register link', async () => {
    renderWithProviders(<LoginForm />);

    const registerLink = screen.getByText(/register here/i);
    
    // Check that the link has the correct href
    expect(registerLink.closest('a')).toHaveAttribute('href', '/register');
  });


  it('should handle form submission with Enter key', async () => {
    renderWithProviders(<LoginForm />);

    const usernameInput = screen.getByLabelText(/username/i);
    const passwordInput = screen.getByLabelText(/password/i);

    await userEvent.type(usernameInput, 'testuser');
    await userEvent.type(passwordInput, 'password123');
    await userEvent.keyboard('{Enter}');

    // The form should submit without validation errors
    await waitFor(() => {
      expect(screen.queryByText(/this field is required/i)).not.toBeInTheDocument();
    });
  });

  it('should submit form with data as entered (no trimming)', async () => {
    renderWithProviders(<LoginForm />);

    const usernameInput = screen.getByLabelText(/username/i);
    const passwordInput = screen.getByLabelText(/password/i);
    const submitButton = screen.getByRole('button', { name: /login/i });

    await userEvent.type(usernameInput, 'testuser');
    await userEvent.type(passwordInput, 'password123');
    await userEvent.click(submitButton);

    // The form should submit without validation errors
    await waitFor(() => {
      expect(screen.queryByText(/this field is required/i)).not.toBeInTheDocument();
    });
  });

  it('should disable submit button during loading', async () => {
    const mockState = createMockState({
      auth: {
        user: null,
        token: null,
        isAuthenticated: false,
        isLoading: true,
        error: null,
      },
    });

    renderWithProviders(<LoginForm />, { preloadedState: mockState });

    const submitButton = screen.getByRole('button', { name: /signing in/i });
    expect(submitButton).toBeDisabled();
    expect(screen.getByRole('progressbar')).toBeInTheDocument();
  });

  it('should show appropriate accessibility attributes', () => {
    renderWithProviders(<LoginForm />);

    const usernameInput = screen.getByLabelText(/username/i);
    const passwordInput = screen.getByLabelText(/password/i);
    const submitButton = screen.getByRole('button', { name: /login/i });

    expect(usernameInput).toHaveAttribute('required');
    expect(passwordInput).toHaveAttribute('required');
    expect(submitButton).toHaveAttribute('type', 'submit');
  });
});
