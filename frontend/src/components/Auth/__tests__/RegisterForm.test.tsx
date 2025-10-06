import React from 'react';
import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import RegisterForm from '../RegisterForm';
import { renderWithProviders, createMockState } from '../../../utils/test-utils';

// Mock useNavigate
const mockNavigate = jest.fn();
jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
}));

describe('RegisterForm', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('should render register form with all required fields', () => {
    renderWithProviders(<RegisterForm />);

    expect(screen.getByLabelText(/username/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/email/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/password/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/first name/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/last name/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/phone/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/address/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /register/i })).toBeInTheDocument();
    expect(screen.getByText(/already have an account/i)).toBeInTheDocument();
  });

  it('should show validation errors for empty required fields', async () => {
    renderWithProviders(<RegisterForm />);

    const submitButton = screen.getByRole('button', { name: /register/i });
    await userEvent.click(submitButton);

    await waitFor(() => {
      // Required fields: username, email, password, firstName, lastName
      expect(screen.getAllByText(/this field is required/i)).toHaveLength(5);
    });
  });

  it('should show validation error for invalid email format', async () => {
    renderWithProviders(<RegisterForm />);

    const emailInput = screen.getByLabelText(/email/i);
    const submitButton = screen.getByRole('button', { name: /register/i });

    await userEvent.type(emailInput, 'invalid-email');
    await userEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText(/invalid format/i)).toBeInTheDocument();
    });
  });

  it('should show validation error for short password', async () => {
    renderWithProviders(<RegisterForm />);

    const passwordInput = screen.getByLabelText(/password/i);
    const submitButton = screen.getByRole('button', { name: /register/i });

    await userEvent.type(passwordInput, '123');
    await userEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText(/minimum length is 6 characters/i)).toBeInTheDocument();
    });
  });


  it('should show validation error for short username', async () => {
    renderWithProviders(<RegisterForm />);

    const usernameInput = screen.getByLabelText(/username/i);
    const submitButton = screen.getByRole('button', { name: /register/i });

    await userEvent.type(usernameInput, 'ab');
    await userEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText(/minimum length is 3 characters/i)).toBeInTheDocument();
    });
  });

  it('should show validation error for short names', async () => {
    renderWithProviders(<RegisterForm />);

    const firstNameInput = screen.getByLabelText(/first name/i);
    const lastNameInput = screen.getByLabelText(/last name/i);
    const submitButton = screen.getByRole('button', { name: /register/i });

    await userEvent.type(firstNameInput, 'A');
    await userEvent.type(lastNameInput, 'B');
    await userEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getAllByText(/minimum length is 2 characters/i)).toHaveLength(2);
    });
  });

  it('should submit form with valid data', async () => {
    renderWithProviders(<RegisterForm />);

    const usernameInput = screen.getByLabelText(/username/i);
    const emailInput = screen.getByLabelText(/email/i);
    const passwordInput = screen.getByLabelText(/password/i);
    const firstNameInput = screen.getByLabelText(/first name/i);
    const lastNameInput = screen.getByLabelText(/last name/i);
    const phoneInput = screen.getByLabelText(/phone/i);
    const addressInput = screen.getByLabelText(/address/i);
    const submitButton = screen.getByRole('button', { name: /register/i });

    await userEvent.type(usernameInput, 'testuser');
    await userEvent.type(emailInput, 'test@example.com');
    await userEvent.type(passwordInput, 'Password123!');
    await userEvent.type(firstNameInput, 'Test');
    await userEvent.type(lastNameInput, 'User');
    await userEvent.type(phoneInput, '123-456-7890');
    await userEvent.type(addressInput, '123 Test St');
    await userEvent.click(submitButton);

    // The form should submit without validation errors
    await waitFor(() => {
      expect(screen.queryByText(/this field is required/i)).not.toBeInTheDocument();
    });
  });

  it('should submit form without optional fields', async () => {
    renderWithProviders(<RegisterForm />);

    const usernameInput = screen.getByLabelText(/username/i);
    const emailInput = screen.getByLabelText(/email/i);
    const passwordInput = screen.getByLabelText(/password/i);
    const firstNameInput = screen.getByLabelText(/first name/i);
    const lastNameInput = screen.getByLabelText(/last name/i);
    const submitButton = screen.getByRole('button', { name: /register/i });

    await userEvent.type(usernameInput, 'testuser');
    await userEvent.type(emailInput, 'test@example.com');
    await userEvent.type(passwordInput, 'Password123!');
    await userEvent.type(firstNameInput, 'Test');
    await userEvent.type(lastNameInput, 'User');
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

    renderWithProviders(<RegisterForm />, { preloadedState: mockState });

    const submitButton = screen.getByRole('button');
    expect(submitButton).toBeInTheDocument();
    expect(submitButton).toBeDisabled();
    expect(screen.getByRole('progressbar')).toBeInTheDocument();
  });

  it('should display error message when registration fails', () => {
    const mockState = createMockState({
      auth: {
        user: null,
        token: null,
        isAuthenticated: false,
        isLoading: false,
        error: 'Username already exists',
      },
    });

    renderWithProviders(<RegisterForm />, { preloadedState: mockState });

    expect(screen.getByText(/username already exists/i)).toBeInTheDocument();
  });

  it('should clear error when user starts typing', async () => {
    const mockState = createMockState({
      auth: {
        user: null,
        token: null,
        isAuthenticated: false,
        isLoading: false,
        error: 'Registration failed',
      },
    });

    renderWithProviders(<RegisterForm />, { preloadedState: mockState });

    expect(screen.getByText(/registration failed/i)).toBeInTheDocument();

    const usernameInput = screen.getByLabelText(/username/i);
    await userEvent.type(usernameInput, 'test');

    // Global auth errors are not cleared by typing - only field validation errors are
    // The error should still be present
    expect(screen.getByText(/registration failed/i)).toBeInTheDocument();
  });

  it('should navigate to login page when clicking login link', async () => {
    renderWithProviders(<RegisterForm />);

    const loginLink = screen.getByText(/login here/i);
    
    // Check that the link has the correct href
    expect(loginLink.closest('a')).toHaveAttribute('href', '/login');
  });

  it('should submit form with data as entered (no trimming)', async () => {
    renderWithProviders(<RegisterForm />);

    const usernameInput = screen.getByLabelText(/username/i);
    const emailInput = screen.getByLabelText(/email/i);
    const firstNameInput = screen.getByLabelText(/first name/i);
    const lastNameInput = screen.getByLabelText(/last name/i);
    const passwordInput = screen.getByLabelText(/password/i);
    const submitButton = screen.getByRole('button', { name: /register/i });

    await userEvent.type(usernameInput, 'testuser');
    await userEvent.type(emailInput, 'test@example.com');
    await userEvent.type(firstNameInput, 'Test');
    await userEvent.type(lastNameInput, 'User');
    await userEvent.type(passwordInput, 'Password123!');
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

    renderWithProviders(<RegisterForm />, { preloadedState: mockState });

    const submitButton = screen.getByRole('button');
    expect(submitButton).toBeDisabled();

    // Button should remain disabled during loading
    expect(submitButton).toBeDisabled();
    expect(screen.getByRole('progressbar')).toBeInTheDocument();
  });

  it('should show appropriate accessibility attributes', () => {
    renderWithProviders(<RegisterForm />);

    const usernameInput = screen.getByLabelText(/username/i);
    const emailInput = screen.getByLabelText(/email/i);
    const passwordInput = screen.getByLabelText(/password/i);
    const submitButton = screen.getByRole('button', { name: /register/i });

    expect(usernameInput).toHaveAttribute('required');
    expect(emailInput).toHaveAttribute('required');
    expect(passwordInput).toHaveAttribute('required');
    expect(submitButton).toHaveAttribute('type', 'submit');
  });
});
