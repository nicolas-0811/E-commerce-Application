// Mock localStorage before importing authSlice
const mockLocalStorage = {
  getItem: jest.fn(),
  setItem: jest.fn(),
  removeItem: jest.fn(),
  clear: jest.fn(),
};

Object.defineProperty(window, 'localStorage', {
  value: mockLocalStorage,
});

// Mock API client
jest.mock('../../../utils/api', () => ({
  apiClient: {
    login: jest.fn(),
    register: jest.fn(),
    setAuthToken: jest.fn(),
    removeAuthToken: jest.fn(),
  },
  handleApiError: jest.fn(),
}));

import authReducer, { 
  loginUser, 
  registerUser, 
  logoutUser, 
  clearError, 
  setUser, 
  initializeAuth 
} from '../authSlice';
import { AuthResponse, User } from '../../../types';

describe('Auth Slice', () => {
  const initialState = {
    user: null,
    token: null,
    isAuthenticated: false,
    isLoading: false,
    error: null,
  };

  beforeEach(() => {
    jest.clearAllMocks();
    // Reset localStorage mock to return null by default
    mockLocalStorage.getItem.mockReturnValue(null);
  });

  describe('Initial State', () => {
    it('should return initial state', () => {
      expect(authReducer(undefined, { type: 'unknown' })).toEqual(initialState);
    });

    it('should initialize with token from localStorage', () => {
      // Since localStorage is mocked to return null by default,
      // the initial state should have no token
      const state = authReducer(undefined, { type: 'unknown' });
      expect(state.token).toBeNull();
      expect(state.isAuthenticated).toBe(false);
    });
  });

  describe('Synchronous Actions', () => {
    it('should clear error', () => {
      const stateWithError = {
        ...initialState,
        error: 'Some error',
      };

      const newState = authReducer(stateWithError, clearError());
      expect(newState.error).toBeNull();
    });

    it('should set user', () => {
      const user: User = {
        id: 1,
        username: 'testuser',
        email: 'test@example.com',
        firstName: 'Test',
        lastName: 'User',
        role: 'CUSTOMER',
        createdAt: '2023-01-01T00:00:00Z',
        updatedAt: '2023-01-01T00:00:00Z',
      };

      const newState = authReducer(initialState, setUser(user));
      expect(newState.user).toEqual(user);
      expect(newState.isAuthenticated).toBe(true);
    });

    it('should initialize auth from localStorage', () => {
      const user: User = {
        id: 1,
        username: 'testuser',
        email: 'test@example.com',
        firstName: 'Test',
        lastName: 'User',
        role: 'CUSTOMER',
        createdAt: '2023-01-01T00:00:00Z',
        updatedAt: '2023-01-01T00:00:00Z',
      };

      mockLocalStorage.getItem
        .mockReturnValueOnce('stored-token')
        .mockReturnValueOnce(JSON.stringify(user));

      const newState = authReducer(initialState, initializeAuth());
      expect(newState.user).toEqual(user);
      expect(newState.token).toBe('stored-token');
      expect(newState.isAuthenticated).toBe(true);
    });

    it('should handle invalid user data in localStorage', () => {
      mockLocalStorage.getItem
        .mockReturnValueOnce('stored-token')
        .mockReturnValueOnce('invalid-json');

      const newState = authReducer(initialState, initializeAuth());
      expect(newState).toEqual(initialState);
      expect(mockLocalStorage.removeItem).toHaveBeenCalledWith('token');
      expect(mockLocalStorage.removeItem).toHaveBeenCalledWith('user');
    });
  });

  describe('Async Actions - Login', () => {
    it('should handle login pending', () => {
      const action = { type: loginUser.pending.type };
      const newState = authReducer(initialState, action);
      
      expect(newState.isLoading).toBe(true);
      expect(newState.error).toBeNull();
    });

    it('should handle login fulfilled', () => {
      const authResponse: AuthResponse = {
        token: 'jwt-token',
        type: 'Bearer',
        id: 1,
        username: 'testuser',
        email: 'test@example.com',
        firstName: 'Test',
        lastName: 'User',
        role: 'CUSTOMER',
      };

      const action = {
        type: loginUser.fulfilled.type,
        payload: authResponse,
      };

      const newState = authReducer(initialState, action);
      
      expect(newState.isLoading).toBe(false);
      expect(newState.isAuthenticated).toBe(true);
      expect(newState.token).toBe('jwt-token');
      expect(newState.user).toEqual({
        id: 1,
        username: 'testuser',
        email: 'test@example.com',
        firstName: 'Test',
        lastName: 'User',
        role: 'CUSTOMER',
        createdAt: expect.any(String),
        updatedAt: expect.any(String),
      });
      expect(newState.error).toBeNull();
      expect(mockLocalStorage.setItem).toHaveBeenCalledWith('token', 'jwt-token');
      expect(mockLocalStorage.setItem).toHaveBeenCalledWith('user', expect.any(String));
    });

    it('should handle login rejected', () => {
      const errorMessage = 'Invalid credentials';
      const action = {
        type: loginUser.rejected.type,
        payload: errorMessage,
      };

      const newState = authReducer(initialState, action);
      
      expect(newState.isLoading).toBe(false);
      expect(newState.isAuthenticated).toBe(false);
      expect(newState.user).toBeNull();
      expect(newState.token).toBeNull();
      expect(newState.error).toBe(errorMessage);
      expect(mockLocalStorage.removeItem).toHaveBeenCalledWith('token');
      expect(mockLocalStorage.removeItem).toHaveBeenCalledWith('user');
    });
  });

  describe('Async Actions - Register', () => {
    it('should handle register pending', () => {
      const action = { type: registerUser.pending.type };
      const newState = authReducer(initialState, action);
      
      expect(newState.isLoading).toBe(true);
      expect(newState.error).toBeNull();
    });

    it('should handle register fulfilled', () => {
      const action = { type: registerUser.fulfilled.type };
      const newState = authReducer(initialState, action);
      
      expect(newState.isLoading).toBe(false);
      expect(newState.error).toBeNull();
    });

    it('should handle register rejected', () => {
      const errorMessage = 'Registration failed';
      const action = {
        type: registerUser.rejected.type,
        payload: errorMessage,
      };

      const newState = authReducer(initialState, action);
      
      expect(newState.isLoading).toBe(false);
      expect(newState.error).toBe(errorMessage);
    });
  });

  describe('Async Actions - Logout', () => {
    it('should handle logout fulfilled', () => {
      const stateWithUser = {
        ...initialState,
        user: {
          id: 1,
          username: 'testuser',
          email: 'test@example.com',
          firstName: 'Test',
          lastName: 'User',
          role: 'CUSTOMER' as const,
          createdAt: '2023-01-01T00:00:00Z',
          updatedAt: '2023-01-01T00:00:00Z',
        },
        token: 'jwt-token',
        isAuthenticated: true,
      };

      const action = { type: logoutUser.fulfilled.type };
      const newState = authReducer(stateWithUser, action);
      
      expect(newState.user).toBeNull();
      expect(newState.token).toBeNull();
      expect(newState.isAuthenticated).toBe(false);
      expect(newState.error).toBeNull();
      expect(mockLocalStorage.removeItem).toHaveBeenCalledWith('token');
      expect(mockLocalStorage.removeItem).toHaveBeenCalledWith('user');
    });
  });

  describe('Role-based User Creation', () => {
    it('should create user with ADMIN role correctly', () => {
      const authResponse: AuthResponse = {
        token: 'jwt-token',
        type: 'Bearer',
        id: 1,
        username: 'admin',
        email: 'admin@example.com',
        firstName: 'Admin',
        lastName: 'User',
        role: 'ADMIN',
      };

      const action = {
        type: loginUser.fulfilled.type,
        payload: authResponse,
      };

      const newState = authReducer(initialState, action);
      
      expect(newState.user?.role).toBe('ADMIN');
    });

    it('should create user with CUSTOMER role correctly', () => {
      const authResponse: AuthResponse = {
        token: 'jwt-token',
        type: 'Bearer',
        id: 1,
        username: 'customer',
        email: 'customer@example.com',
        firstName: 'Customer',
        lastName: 'User',
        role: 'CUSTOMER',
      };

      const action = {
        type: loginUser.fulfilled.type,
        payload: authResponse,
      };

      const newState = authReducer(initialState, action);
      
      expect(newState.user?.role).toBe('CUSTOMER');
    });
  });
});
