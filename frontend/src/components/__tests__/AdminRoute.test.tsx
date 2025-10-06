import React from 'react';
import { screen } from '@testing-library/react';
import AdminRoute from '../AdminRoute';
import { renderWithProviders, createMockState, createUnauthenticatedMockState } from '../../utils/test-utils';

// Mock child component
const MockChildComponent = () => <div data-testid="admin-content">Admin Content</div>;

// Mock useLocation
const mockLocation = { pathname: '/admin/users', state: null, key: 'test' };
jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useLocation: () => mockLocation,
  Navigate: ({ to, state }: { to: string; state?: any }) => (
    <div data-testid="navigate" data-to={to} data-state={JSON.stringify(state)}>
      Navigate to {to}
    </div>
  ),
}));

describe('AdminRoute', () => {
  it('should render children when user is authenticated admin', () => {
    const mockState = createMockState({
      auth: {
        user: {
          id: 1,
          username: 'admin',
          email: 'admin@example.com',
          firstName: 'Admin',
          lastName: 'User',
          role: 'ADMIN',
          createdAt: '2023-01-01T00:00:00Z',
          updatedAt: '2023-01-01T00:00:00Z',
        },
        token: 'mock-token',
        isAuthenticated: true,
        isLoading: false,
        error: null,
      },
    });

    renderWithProviders(
      <AdminRoute>
        <MockChildComponent />
      </AdminRoute>,
      { preloadedState: mockState }
    );

    expect(screen.getByTestId('admin-content')).toBeInTheDocument();
    expect(screen.getByText('Admin Content')).toBeInTheDocument();
  });

  it('should redirect to login when user is not authenticated', () => {
    const mockState = createUnauthenticatedMockState();

    renderWithProviders(
      <AdminRoute>
        <MockChildComponent />
      </AdminRoute>,
      { preloadedState: mockState }
    );

    expect(screen.getByTestId('navigate')).toBeInTheDocument();
    expect(screen.getByTestId('navigate')).toHaveAttribute('data-to', '/login');
    expect(screen.queryByTestId('admin-content')).not.toBeInTheDocument();
  });

  it('should redirect to home when user is authenticated but not admin', () => {
    const mockState = createMockState({
      auth: {
        user: {
          id: 1,
          username: 'customer',
          email: 'customer@example.com',
          firstName: 'Customer',
          lastName: 'User',
          role: 'CUSTOMER',
          createdAt: '2023-01-01T00:00:00Z',
          updatedAt: '2023-01-01T00:00:00Z',
        },
        token: 'mock-token',
        isAuthenticated: true,
        isLoading: false,
        error: null,
      },
    });

    renderWithProviders(
      <AdminRoute>
        <MockChildComponent />
      </AdminRoute>,
      { preloadedState: mockState }
    );

    expect(screen.getByTestId('navigate')).toBeInTheDocument();
    expect(screen.getByTestId('navigate')).toHaveAttribute('data-to', '/');
    expect(screen.queryByTestId('admin-content')).not.toBeInTheDocument();
  });

  it('should redirect to home when user is null but authenticated flag is true', () => {
    const mockState = createMockState({
      auth: {
        user: null,
        token: 'mock-token',
        isAuthenticated: true,
        isLoading: false,
        error: null,
      },
    });

    renderWithProviders(
      <AdminRoute>
        <MockChildComponent />
      </AdminRoute>,
      { preloadedState: mockState }
    );

    expect(screen.getByTestId('navigate')).toBeInTheDocument();
    expect(screen.getByTestId('navigate')).toHaveAttribute('data-to', '/');
    expect(screen.queryByTestId('admin-content')).not.toBeInTheDocument();
  });

  it('should pass location state when redirecting to login', () => {
    const mockState = createUnauthenticatedMockState();

    renderWithProviders(
      <AdminRoute>
        <MockChildComponent />
      </AdminRoute>,
      { preloadedState: mockState }
    );

    const navigateElement = screen.getByTestId('navigate');
    expect(navigateElement).toHaveAttribute('data-to', '/login');
    
    const stateData = navigateElement.getAttribute('data-state');
    expect(stateData).toContain('from');
    expect(stateData).toContain('/admin/users');
  });

  it('should handle multiple children', () => {
    const mockState = createMockState({
      auth: {
        user: {
          id: 1,
          username: 'admin',
          email: 'admin@example.com',
          firstName: 'Admin',
          lastName: 'User',
          role: 'ADMIN',
          createdAt: '2023-01-01T00:00:00Z',
          updatedAt: '2023-01-01T00:00:00Z',
        },
        token: 'mock-token',
        isAuthenticated: true,
        isLoading: false,
        error: null,
      },
    });

    const MultipleChildren = () => (
      <>
        <MockChildComponent />
        <div data-testid="additional-content">Additional Content</div>
      </>
    );

    renderWithProviders(
      <AdminRoute>
        <MultipleChildren />
      </AdminRoute>,
      { preloadedState: mockState }
    );

    expect(screen.getByTestId('admin-content')).toBeInTheDocument();
    expect(screen.getByTestId('additional-content')).toBeInTheDocument();
    expect(screen.getByText('Admin Content')).toBeInTheDocument();
    expect(screen.getByText('Additional Content')).toBeInTheDocument();
  });

  it('should handle fragment children', () => {
    const mockState = createMockState({
      auth: {
        user: {
          id: 1,
          username: 'admin',
          email: 'admin@example.com',
          firstName: 'Admin',
          lastName: 'User',
          role: 'ADMIN',
          createdAt: '2023-01-01T00:00:00Z',
          updatedAt: '2023-01-01T00:00:00Z',
        },
        token: 'mock-token',
        isAuthenticated: true,
        isLoading: false,
        error: null,
      },
    });

    renderWithProviders(
      <AdminRoute>
        <React.Fragment>
          <MockChildComponent />
        </React.Fragment>
      </AdminRoute>,
      { preloadedState: mockState }
    );

    expect(screen.getByTestId('admin-content')).toBeInTheDocument();
  });

  it('should handle empty children', () => {
    const mockState = createMockState({
      auth: {
        user: {
          id: 1,
          username: 'admin',
          email: 'admin@example.com',
          firstName: 'Admin',
          lastName: 'User',
          role: 'ADMIN',
          createdAt: '2023-01-01T00:00:00Z',
          updatedAt: '2023-01-01T00:00:00Z',
        },
        token: 'mock-token',
        isAuthenticated: true,
        isLoading: false,
        error: null,
      },
    });

    renderWithProviders(
      <AdminRoute>
        {null}
      </AdminRoute>,
      { preloadedState: mockState }
    );

    expect(screen.queryByTestId('admin-content')).not.toBeInTheDocument();
    expect(screen.queryByTestId('navigate')).not.toBeInTheDocument();
  });
});
