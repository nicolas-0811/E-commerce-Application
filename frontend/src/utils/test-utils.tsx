import React, { ReactElement } from 'react';
import { render, RenderOptions } from '@testing-library/react';
import { Provider } from 'react-redux';
import { BrowserRouter } from 'react-router-dom';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import { configureStore } from '@reduxjs/toolkit';
import { RootState } from '../store/store';
import cartReducer from '../store/slices/cartSlice';
import productReducer from '../store/slices/productSlice';
import orderReducer from '../store/slices/orderSlice';
import usersReducer from '../store/slices/usersSlice';

// Mock auth reducer to avoid localStorage access
const mockAuthReducer = (state: any = {
  user: null,
  token: null,
  isAuthenticated: false,
  isLoading: false,
  error: null,
}, action: any) => {
  // Handle specific actions that might be dispatched during tests
         switch (action.type) {
           case 'auth/clearError':
             return { ...state, error: null };
           case 'auth/register/pending':
             return { ...state, isLoading: true, error: null };
           case 'auth/register/fulfilled':
             return { ...state, isLoading: false, error: null };
           case 'auth/register/rejected':
             return { ...state, isLoading: false, error: action.payload || 'Registration failed' };
           case 'auth/login/pending':
             return { ...state, isLoading: true, error: null };
           case 'auth/login/fulfilled':
             return { ...state, isLoading: false, error: null, isAuthenticated: true };
           case 'auth/login/rejected':
             return { ...state, isLoading: false, error: action.payload || 'Login failed' };
           case 'auth/logout':
             return { ...state, user: null, token: null, isAuthenticated: false, error: null };
           default:
             return state;
         }
};

// Create a theme for testing
const theme = createTheme();

// Create a test store
export const createTestStore = (preloadedState?: Partial<RootState>) => {
  return configureStore({
    reducer: {
      auth: mockAuthReducer,
      cart: cartReducer,
      products: productReducer,
      orders: orderReducer,
      users: usersReducer,
    },
    preloadedState: preloadedState ? {
      ...createMockState(),
      ...preloadedState,
    } : createMockState(),
    middleware: (getDefaultMiddleware) =>
      getDefaultMiddleware({
        serializableCheck: {
          ignoredActions: ['persist/PERSIST', 'persist/REHYDRATE'],
        },
      }),
  });
};

// Custom render function with providers
interface CustomRenderOptions extends Omit<RenderOptions, 'wrapper'> {
  preloadedState?: Partial<RootState>;
  store?: ReturnType<typeof createTestStore>;
}

export const renderWithProviders = (
  ui: ReactElement,
  {
    preloadedState = {},
    store = createTestStore(preloadedState),
    ...renderOptions
  }: CustomRenderOptions = {}
) => {
  const Wrapper = ({ children }: { children: React.ReactNode }) => (
    <Provider store={store}>
      <BrowserRouter>
        <ThemeProvider theme={theme}>
          {children}
        </ThemeProvider>
      </BrowserRouter>
    </Provider>
  );

  return {
    store,
    ...render(ui, { wrapper: Wrapper, ...renderOptions }),
  };
};

// Mock user data for testing
export const mockUser = {
  id: 1,
  username: 'testuser',
  email: 'test@example.com',
  firstName: 'Test',
  lastName: 'User',
  role: 'CUSTOMER' as const,
  createdAt: '2023-01-01T12:00:00Z',
  updatedAt: '2023-01-01T00:00:00Z',
};

export const mockAdminUser = {
  id: 1,
  username: 'admin',
  email: 'admin@example.com',
  firstName: 'Admin',
  lastName: 'User',
  role: 'ADMIN' as const,
  createdAt: '2023-01-01T12:00:00Z',
  updatedAt: '2023-01-01T00:00:00Z',
};

// Mock product data for testing
export const mockProduct = {
  id: 1,
  name: 'Test Product',
  description: 'Test Description',
  price: 99.99,
  stockQuantity: 10,
  category: 'Electronics',
  imageUrl: 'test.jpg',
  isActive: true,
  createdAt: '2023-01-01T12:00:00Z',
  updatedAt: '2023-01-01T00:00:00Z',
};

// Mock cart item data for testing
export const mockCartItem = {
  product: mockProduct,
  quantity: 2,
};

// Mock order data for testing
export const mockOrder = {
  id: 1,
  userId: 1,
  username: 'testuser',
  orderItems: [
    {
      id: 1,
      productId: 1,
      productName: 'Test Product',
      quantity: 2,
      unitPrice: 99.99,
      subtotal: 199.98,
    },
  ],
  status: 'PENDING' as const,
  totalAmount: 199.98,
  shippingAddress: '123 Test St',
  notes: 'Test notes',
  createdAt: '2023-01-01T12:00:00Z',
  updatedAt: '2023-01-01T00:00:00Z',
};

// Mock auth state for testing
export const mockAuthState = {
  user: mockUser,
  token: 'mock-jwt-token',
  isAuthenticated: true,
  isLoading: false,
  error: null,
};

// Mock unauthenticated auth state for testing
export const mockUnauthenticatedAuthState = {
  user: null,
  token: null,
  isAuthenticated: false,
  isLoading: false,
  error: null,
};

export const mockAdminAuthState = {
  user: mockAdminUser,
  token: 'mock-jwt-token',
  isAuthenticated: true,
  isLoading: false,
  error: null,
};

// Mock cart state for testing
export const mockCartState = {
  items: [mockCartItem],
  totalItems: 2,
  totalAmount: 199.98,
};

// Mock products state for testing
export const mockProductsState = {
  products: [mockProduct],
  currentProduct: null,
  categories: ['Electronics', 'Clothing', 'Books'],
  isLoading: false,
  error: null,
  totalPages: 1,
  currentPage: 0,
  totalElements: 1,
  filters: {
    name: '',
    category: '',
    minPrice: undefined,
    maxPrice: undefined,
    page: 0,
    size: 10,
  },
};

// Mock orders state for testing
export const mockOrdersState = {
  orders: [mockOrder],
  currentOrder: null,
  isLoading: false,
  error: null,
  totalPages: 1,
  currentPage: 0,
  totalElements: 1,
};

// Mock users state for testing
export const mockUsersState = {
  users: [mockUser, mockAdminUser],
  isLoading: false,
  error: null,
};

// Helper to create complete mock state
export const createMockState = (overrides: Partial<RootState> = {}): RootState => ({
  auth: mockUnauthenticatedAuthState,
  cart: mockCartState,
  products: mockProductsState,
  orders: mockOrdersState,
  users: mockUsersState,
  ...overrides,
});

// Helper to create mock state for unauthenticated user
export const createUnauthenticatedMockState = (): RootState => ({
  auth: {
    user: null,
    token: null,
    isAuthenticated: false,
    isLoading: false,
    error: null,
  },
  cart: mockCartState,
  products: mockProductsState,
  orders: mockOrdersState,
  users: mockUsersState,
});
