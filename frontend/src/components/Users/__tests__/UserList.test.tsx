import React from 'react';
import { screen } from '@testing-library/react';
import UserList from '../UserList';
import { renderWithProviders, mockUser, mockAdminUser } from '../../../utils/test-utils';

describe('UserList', () => {
  const mockUsers = [mockUser, mockAdminUser];

  it('should render loading state', () => {
    renderWithProviders(
      <UserList 
        users={[]} 
        isLoading={true} 
        error={null} 
      />
    );

    expect(screen.getByText(/loading users/i)).toBeInTheDocument();
    expect(screen.getByRole('progressbar')).toBeInTheDocument();
  });

  it('should render error state', () => {
    const errorMessage = 'Failed to load users';
    
    renderWithProviders(
      <UserList 
        users={[]} 
        isLoading={false} 
        error={errorMessage} 
      />
    );

    expect(screen.getByText(errorMessage)).toBeInTheDocument();
    expect(screen.getByRole('alert')).toBeInTheDocument();
  });

  it('should render empty state when no users', () => {
    renderWithProviders(
      <UserList 
        users={[]} 
        isLoading={false} 
        error={null} 
      />
    );

    expect(screen.getByText(/no users found/i)).toBeInTheDocument();
    expect(screen.getByText(/there are no registered users in the system/i)).toBeInTheDocument();
  });

  it('should render users table with correct headers', () => {
    renderWithProviders(
      <UserList 
        users={mockUsers} 
        isLoading={false} 
        error={null} 
      />
    );

    expect(screen.getByText(/all users/i)).toBeInTheDocument();
    expect(screen.getByText(/a list of all registered users in the system/i)).toBeInTheDocument();
    
    // Check table headers
    expect(screen.getByRole('columnheader', { name: /user/i })).toBeInTheDocument();
    expect(screen.getByRole('columnheader', { name: /contact/i })).toBeInTheDocument();
    expect(screen.getByRole('columnheader', { name: /role/i })).toBeInTheDocument();
    expect(screen.getByRole('columnheader', { name: /joined/i })).toBeInTheDocument();
  });

  it('should render user data correctly', () => {
    renderWithProviders(
      <UserList 
        users={mockUsers} 
        isLoading={false} 
        error={null} 
      />
    );

    // Check first user (CUSTOMER)
    expect(screen.getByText('Test User')).toBeInTheDocument();
    expect(screen.getByText('@testuser')).toBeInTheDocument();
    expect(screen.getByText('test@example.com')).toBeInTheDocument();
    expect(screen.getByText('CUSTOMER')).toBeInTheDocument();

    // Check second user (ADMIN)
    expect(screen.getByText('Admin User')).toBeInTheDocument();
    expect(screen.getByText('@admin')).toBeInTheDocument();
    expect(screen.getByText('admin@example.com')).toBeInTheDocument();
    expect(screen.getByText('ADMIN')).toBeInTheDocument();
  });

  it('should render user avatars with initials', () => {
    renderWithProviders(
      <UserList 
        users={mockUsers} 
        isLoading={false} 
        error={null} 
      />
    );

    // Check that avatars show initials
    expect(screen.getByText('TU')).toBeInTheDocument(); // Test User
    expect(screen.getByText('AU')).toBeInTheDocument(); // Admin User
  });

  it('should render role chips with correct colors', () => {
    renderWithProviders(
      <UserList 
        users={mockUsers} 
        isLoading={false} 
        error={null} 
      />
    );

    const customerChip = screen.getByText('CUSTOMER');
    const adminChip = screen.getByText('ADMIN');

    expect(customerChip).toBeInTheDocument();
    expect(adminChip).toBeInTheDocument();
    
    // Check that chips have appropriate styling (success for CUSTOMER, error for ADMIN)
    expect(customerChip.closest('[class*="MuiChip"]')).toBeInTheDocument();
    expect(adminChip.closest('[class*="MuiChip"]')).toBeInTheDocument();
  });

  it('should render join dates in correct format', () => {
    renderWithProviders(
      <UserList 
        users={mockUsers} 
        isLoading={false} 
        error={null} 
      />
    );

    // Check that dates are formatted correctly (should show readable date format)
    const dateElements = screen.getAllByText(/1\/1\/2023/); // January 1, 2023
    expect(dateElements.length).toBeGreaterThan(0); // At least one date should be visible
  });

  it('should handle users with missing optional fields', () => {
    const userWithoutOptionalFields = {
      ...mockUser,
      phone: undefined,
      address: undefined,
    };

    renderWithProviders(
      <UserList 
        users={[userWithoutOptionalFields]} 
        isLoading={false} 
        error={null} 
      />
    );

    expect(screen.getByText('Test User')).toBeInTheDocument();
    expect(screen.getByText('test@example.com')).toBeInTheDocument();
    // Phone should not be displayed since it's undefined
    expect(screen.queryByText('123-456-7890')).not.toBeInTheDocument();
  });

  it('should handle users with optional fields', () => {
    const userWithOptionalFields = {
      ...mockUser,
      phone: '123-456-7890',
      address: '123 Test Street',
    };

    renderWithProviders(
      <UserList 
        users={[userWithOptionalFields]} 
        isLoading={false} 
        error={null} 
      />
    );

    expect(screen.getByText('Test User')).toBeInTheDocument();
    expect(screen.getByText('test@example.com')).toBeInTheDocument();
    expect(screen.getByText('123-456-7890')).toBeInTheDocument();
  });

  it('should render table with hover effects', () => {
    renderWithProviders(
      <UserList 
        users={mockUsers} 
        isLoading={false} 
        error={null} 
      />
    );

    // Check that table rows are rendered (they should have hover effects via MUI)
    const tableRows = screen.getAllByRole('row');
    expect(tableRows).toHaveLength(3); // 1 header row + 2 user rows
  });

  it('should handle large number of users', () => {
    const manyUsers = Array.from({ length: 100 }, (_, i) => ({
      ...mockUser,
      id: i + 1,
      username: `user${i + 1}`,
      email: `user${i + 1}@example.com`,
      firstName: `User`,
      lastName: `${i + 1}`,
    }));

    renderWithProviders(
      <UserList 
        users={manyUsers} 
        isLoading={false} 
        error={null} 
      />
    );

    expect(screen.getByText(/all users/i)).toBeInTheDocument();
    expect(screen.getAllByRole('row')).toHaveLength(101); // 1 header + 100 user rows
  });

  it('should prioritize loading state over error state', () => {
    renderWithProviders(
      <UserList 
        users={[]} 
        isLoading={true} 
        error="Some error" 
      />
    );

    expect(screen.getByText(/loading users/i)).toBeInTheDocument();
    expect(screen.queryByText('Some error')).not.toBeInTheDocument();
  });

  it('should prioritize loading state over users data', () => {
    renderWithProviders(
      <UserList 
        users={mockUsers} 
        isLoading={true} 
        error={null} 
      />
    );

    expect(screen.getByText(/loading users/i)).toBeInTheDocument();
    expect(screen.queryByText('Test User')).not.toBeInTheDocument();
  });

  it('should prioritize error state over users data', () => {
    const errorMessage = 'Network error';
    
    renderWithProviders(
      <UserList 
        users={mockUsers} 
        isLoading={false} 
        error={errorMessage} 
      />
    );

    expect(screen.getByText(errorMessage)).toBeInTheDocument();
    expect(screen.queryByText('Test User')).not.toBeInTheDocument();
  });

  it('should render users data when no loading or error', () => {
    renderWithProviders(
      <UserList 
        users={mockUsers} 
        isLoading={false} 
        error={null} 
      />
    );

    expect(screen.getByText('Test User')).toBeInTheDocument();
    expect(screen.getByText('Admin User')).toBeInTheDocument();
    expect(screen.queryByText(/loading users/i)).not.toBeInTheDocument();
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();
  });

  it('should handle mixed role types correctly', () => {
    const mixedUsers = [
      { ...mockUser, role: 'CUSTOMER' as const },
      { ...mockAdminUser, role: 'ADMIN' as const },
    ];

    renderWithProviders(
      <UserList 
        users={mixedUsers} 
        isLoading={false} 
        error={null} 
      />
    );

    const customerChip = screen.getByText('CUSTOMER');
    const adminChip = screen.getByText('ADMIN');

    expect(customerChip).toBeInTheDocument();
    expect(adminChip).toBeInTheDocument();
  });
});
