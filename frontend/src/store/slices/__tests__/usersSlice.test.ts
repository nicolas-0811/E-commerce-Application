import usersReducer, { 
  fetchAllUsers, 
  clearError, 
  clearUsers 
} from '../usersSlice';
import { User } from '../../../types';

// Mock API client
jest.mock('../../../utils/api', () => ({
  apiClient: {
    getAllUsers: jest.fn(),
  },
  handleApiError: jest.fn(),
}));

describe('Users Slice', () => {
  const initialState = {
    users: [],
    isLoading: false,
    error: null,
  };

  const mockUsers: User[] = [
    {
      id: 1,
      username: 'admin',
      email: 'admin@example.com',
      firstName: 'Admin',
      lastName: 'User',
      phone: '123-456-7890',
      address: '123 Admin St',
      role: 'ADMIN',
      createdAt: '2023-01-01T00:00:00Z',
      updatedAt: '2023-01-01T00:00:00Z',
    },
    {
      id: 2,
      username: 'customer1',
      email: 'customer1@example.com',
      firstName: 'Customer',
      lastName: 'One',
      phone: '123-456-7891',
      address: '456 Customer Ave',
      role: 'CUSTOMER',
      createdAt: '2023-01-02T00:00:00Z',
      updatedAt: '2023-01-02T00:00:00Z',
    },
    {
      id: 3,
      username: 'customer2',
      email: 'customer2@example.com',
      firstName: 'Customer',
      lastName: 'Two',
      role: 'CUSTOMER',
      createdAt: '2023-01-03T00:00:00Z',
      updatedAt: '2023-01-03T00:00:00Z',
    },
  ];

  beforeEach(() => {
    jest.clearAllMocks();
  });

  describe('Initial State', () => {
    it('should return initial state', () => {
      expect(usersReducer(undefined, { type: 'unknown' })).toEqual(initialState);
    });
  });

  describe('fetchAllUsers', () => {
    it('should handle fetch users pending', () => {
      const action = { type: fetchAllUsers.pending.type };
      const newState = usersReducer(initialState, action);

      expect(newState.isLoading).toBe(true);
      expect(newState.error).toBeNull();
    });

    it('should handle fetch users fulfilled', () => {
      const action = {
        type: fetchAllUsers.fulfilled.type,
        payload: mockUsers,
      };

      const newState = usersReducer(initialState, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.users).toEqual(mockUsers);
      expect(newState.error).toBeNull();
    });

    it('should handle fetch users rejected', () => {
      const errorMessage = 'Failed to fetch users';
      const action = {
        type: fetchAllUsers.rejected.type,
        payload: errorMessage,
      };

      const newState = usersReducer(initialState, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.error).toBe(errorMessage);
      expect(newState.users).toEqual([]);
    });

    it('should handle empty users response', () => {
      const action = {
        type: fetchAllUsers.fulfilled.type,
        payload: [],
      };

      const newState = usersReducer(initialState, action);

      expect(newState.users).toEqual([]);
      expect(newState.isLoading).toBe(false);
      expect(newState.error).toBeNull();
    });

    it('should handle large number of users', () => {
      const manyUsers = Array.from({ length: 100 }, (_, i) => ({
        id: i + 1,
        username: `user${i + 1}`,
        email: `user${i + 1}@example.com`,
        firstName: `User`,
        lastName: `${i + 1}`,
        role: i === 0 ? 'ADMIN' as const : 'CUSTOMER' as const,
        createdAt: '2023-01-01T00:00:00Z',
        updatedAt: '2023-01-01T00:00:00Z',
      }));

      const action = {
        type: fetchAllUsers.fulfilled.type,
        payload: manyUsers,
      };

      const newState = usersReducer(initialState, action);

      expect(newState.users).toEqual(manyUsers);
      expect(newState.users).toHaveLength(100);
    });
  });

  describe('clearError', () => {
    it('should clear error state', () => {
      const stateWithError = {
        ...initialState,
        error: 'Some error message',
      };

      const action = clearError();
      const newState = usersReducer(stateWithError, action);

      expect(newState.error).toBeNull();
    });

    it('should not affect other state when clearing error', () => {
      const stateWithError = {
        users: mockUsers,
        isLoading: false,
        error: 'Some error message',
      };

      const action = clearError();
      const newState = usersReducer(stateWithError, action);

      expect(newState.error).toBeNull();
      expect(newState.users).toEqual(mockUsers);
      expect(newState.isLoading).toBe(false);
    });

    it('should handle clearing error when no error exists', () => {
      const action = clearError();
      const newState = usersReducer(initialState, action);

      expect(newState.error).toBeNull();
    });
  });

  describe('clearUsers', () => {
    it('should clear users and error state', () => {
      const stateWithUsers = {
        users: mockUsers,
        isLoading: false,
        error: 'Some error',
      };

      const action = clearUsers();
      const newState = usersReducer(stateWithUsers, action);

      expect(newState.users).toEqual([]);
      expect(newState.error).toBeNull();
    });

    it('should not affect loading state when clearing users', () => {
      const stateWithUsers = {
        users: mockUsers,
        isLoading: true,
        error: null,
      };

      const action = clearUsers();
      const newState = usersReducer(stateWithUsers, action);

      expect(newState.users).toEqual([]);
      expect(newState.isLoading).toBe(true);
    });

    it('should handle clearing users when already empty', () => {
      const action = clearUsers();
      const newState = usersReducer(initialState, action);

      expect(newState.users).toEqual([]);
      expect(newState.error).toBeNull();
    });
  });

  describe('State Management', () => {
    it('should maintain state consistency during loading', () => {
      const stateWithUsers = {
        ...initialState,
        users: mockUsers,
      };

      const action = { type: fetchAllUsers.pending.type };
      const newState = usersReducer(stateWithUsers, action);

      expect(newState.isLoading).toBe(true);
      expect(newState.users).toEqual(mockUsers); // Should maintain existing users
      expect(newState.error).toBeNull();
    });

    it('should clear error on successful fetch', () => {
      const stateWithError = {
        ...initialState,
        error: 'Previous error',
      };

      const action = {
        type: fetchAllUsers.fulfilled.type,
        payload: mockUsers,
      };

      const newState = usersReducer(stateWithError, action);

      expect(newState.error).toBeNull();
      expect(newState.users).toEqual(mockUsers);
    });

    it('should handle multiple fetch operations', () => {
      let state = usersReducer(initialState, { type: fetchAllUsers.fulfilled.type, payload: [mockUsers[0]] });
      state = usersReducer(state, { type: fetchAllUsers.fulfilled.type, payload: mockUsers });

      expect(state.users).toEqual(mockUsers);
      expect(state.isLoading).toBe(false);
      expect(state.error).toBeNull();
    });

    it('should handle fetch after clear', () => {
      let state = usersReducer(initialState, { type: fetchAllUsers.fulfilled.type, payload: mockUsers });
      state = usersReducer(state, clearUsers());
      state = usersReducer(state, { type: fetchAllUsers.fulfilled.type, payload: [mockUsers[0]] });

      expect(state.users).toEqual([mockUsers[0]]);
      expect(state.error).toBeNull();
    });
  });

  describe('User Data Validation', () => {
    it('should handle users with missing optional fields', () => {
      const usersWithMissingFields: User[] = [
        {
          id: 1,
          username: 'user1',
          email: 'user1@example.com',
          firstName: 'User',
          lastName: 'One',
          role: 'CUSTOMER',
          createdAt: '2023-01-01T00:00:00Z',
          updatedAt: '2023-01-01T00:00:00Z',
          // phone and address are optional
        },
      ];

      const action = {
        type: fetchAllUsers.fulfilled.type,
        payload: usersWithMissingFields,
      };

      const newState = usersReducer(initialState, action);

      expect(newState.users).toEqual(usersWithMissingFields);
      expect(newState.users[0].phone).toBeUndefined();
      expect(newState.users[0].address).toBeUndefined();
    });

    it('should handle users with all fields populated', () => {
      const completeUser: User = {
        id: 1,
        username: 'completeuser',
        email: 'complete@example.com',
        firstName: 'Complete',
        lastName: 'User',
        phone: '123-456-7890',
        address: '123 Complete St',
        role: 'ADMIN',
        createdAt: '2023-01-01T00:00:00Z',
        updatedAt: '2023-01-01T00:00:00Z',
      };

      const action = {
        type: fetchAllUsers.fulfilled.type,
        payload: [completeUser],
      };

      const newState = usersReducer(initialState, action);

      expect(newState.users).toEqual([completeUser]);
      expect(newState.users[0].phone).toBe('123-456-7890');
      expect(newState.users[0].address).toBe('123 Complete St');
    });

    it('should handle mixed role types', () => {
      const mixedRoleUsers: User[] = [
        {
          id: 1,
          username: 'admin',
          email: 'admin@example.com',
          firstName: 'Admin',
          lastName: 'User',
          role: 'ADMIN',
          createdAt: '2023-01-01T00:00:00Z',
          updatedAt: '2023-01-01T00:00:00Z',
        },
        {
          id: 2,
          username: 'customer',
          email: 'customer@example.com',
          firstName: 'Customer',
          lastName: 'User',
          role: 'CUSTOMER',
          createdAt: '2023-01-01T00:00:00Z',
          updatedAt: '2023-01-01T00:00:00Z',
        },
      ];

      const action = {
        type: fetchAllUsers.fulfilled.type,
        payload: mixedRoleUsers,
      };

      const newState = usersReducer(initialState, action);

      expect(newState.users).toEqual(mixedRoleUsers);
      expect(newState.users[0].role).toBe('ADMIN');
      expect(newState.users[1].role).toBe('CUSTOMER');
    });
  });
});
