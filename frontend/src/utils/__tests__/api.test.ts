// Mock axios before importing api module
jest.mock('axios', () => {
  const mockAxiosInstance = {
    post: jest.fn(),
    get: jest.fn(),
    patch: jest.fn(),
    delete: jest.fn(),
    put: jest.fn(),
    interceptors: {
      request: { use: jest.fn() },
      response: { use: jest.fn() },
    },
  };

  return {
    __esModule: true,
    default: {
      create: jest.fn(() => mockAxiosInstance),
    },
  };
});

import axios from 'axios';
const mockedAxios = axios as jest.Mocked<typeof axios>;

// Get reference to the mocked instance
const mockAxiosInstance = mockedAxios.create() as jest.Mocked<ReturnType<typeof mockedAxios.create>>;

// Mock localStorage before importing api module
const mockLocalStorage = {
  getItem: jest.fn(),
  setItem: jest.fn(),
  removeItem: jest.fn(),
  clear: jest.fn(),
};
Object.defineProperty(window, 'localStorage', {
  value: mockLocalStorage,
});

// Now import the api module
import { apiClient, handleApiError } from '../api';
import { AuthResponse, UserRegistration, LoginRequest, Product, Order } from '../../types';

describe('ApiClient', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    mockLocalStorage.getItem.mockReturnValue('mock-token');
  });

  describe('Authentication', () => {
    it('should login successfully', async () => {
      const mockResponse: AuthResponse = {
        token: 'mock-jwt-token',
        type: 'Bearer',
        id: 1,
        username: 'testuser',
        email: 'test@example.com',
        firstName: 'Test',
        lastName: 'User',
        role: 'CUSTOMER',
      };

      mockAxiosInstance.post.mockResolvedValue({ data: mockResponse });

      const loginRequest: LoginRequest = {
        username: 'testuser',
        password: 'password123',
      };

      const result = await apiClient.login(loginRequest);

      expect(result).toEqual(mockResponse);
      expect(mockAxiosInstance.post).toHaveBeenCalledWith('/auth/signin', loginRequest);
    });

    it('should register user successfully', async () => {
      const mockResponse = 'User registered successfully!';

      mockAxiosInstance.post.mockResolvedValue({ data: mockResponse });

      const registrationData: UserRegistration = {
        username: 'newuser',
        email: 'new@example.com',
        password: 'password123',
        firstName: 'New',
        lastName: 'User',
      };

      const result = await apiClient.register(registrationData);

      expect(result).toBe(mockResponse);
      expect(mockAxiosInstance.post).toHaveBeenCalledWith('/auth/signup', registrationData);
    });
  });

  describe('Products', () => {
    it('should fetch products successfully', async () => {
      const mockProducts = {
        content: [
          {
            id: 1,
            name: 'Test Product',
            description: 'Test Description',
            price: 99.99,
            stockQuantity: 10,
            category: 'Electronics',
            imageUrl: 'test.jpg',
            isActive: true,
            createdAt: '2023-01-01T00:00:00Z',
            updatedAt: '2023-01-01T00:00:00Z',
          },
        ],
        totalElements: 1,
        totalPages: 1,
        pageable: {
          pageNumber: 0,
          pageSize: 10,
          sort: { sorted: false, unsorted: true, empty: true },
          offset: 0,
          paged: true,
          unpaged: false,
        },
        last: true,
        first: true,
        numberOfElements: 1,
        size: 10,
        number: 0,
        empty: false,
      };

      mockAxiosInstance.get.mockResolvedValue({ data: mockProducts });

      const result = await apiClient.getProducts();

      expect(result).toEqual(mockProducts);
    });

    it('should fetch single product successfully', async () => {
      const mockProduct: Product = {
        id: 1,
        name: 'Test Product',
        description: 'Test Description',
        price: 99.99,
        stockQuantity: 10,
        category: 'Electronics',
        imageUrl: 'test.jpg',
        isActive: true,
        createdAt: '2023-01-01T00:00:00Z',
        updatedAt: '2023-01-01T00:00:00Z',
      };

      mockAxiosInstance.get.mockResolvedValue({ data: mockProduct });

      const result = await apiClient.getProduct(1);

      expect(result).toEqual(mockProduct);
      expect(mockAxiosInstance.get).toHaveBeenCalledWith('/products/1');
    });
  });

  describe('Orders', () => {
    it('should create order successfully', async () => {
      const mockOrder: Order = {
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
        status: 'PENDING',
        totalAmount: 199.98,
        shippingAddress: '123 Test St',
        notes: 'Test notes',
        createdAt: '2023-01-01T00:00:00Z',
        updatedAt: '2023-01-01T00:00:00Z',
      };

      mockAxiosInstance.post.mockResolvedValue({ data: mockOrder });

      const orderData = {
        orderItems: [{ productId: 1, quantity: 2 }],
        shippingAddress: '123 Test St',
        notes: 'Test notes',
      };

      const result = await apiClient.createOrder(orderData);

      expect(result).toEqual(mockOrder);
      expect(mockAxiosInstance.post).toHaveBeenCalledWith('/orders', orderData);
    });

    it('should fetch user orders successfully', async () => {
      const mockOrders = {
        content: [
          {
            id: 1,
            userId: 1,
            username: 'testuser',
            orderItems: [],
            status: 'PENDING' as const,
            totalAmount: 99.99,
            createdAt: '2023-01-01T00:00:00Z',
            updatedAt: '2023-01-01T00:00:00Z',
          },
        ],
        totalElements: 1,
        totalPages: 1,
        pageable: {
          pageNumber: 0,
          pageSize: 10,
          sort: { sorted: false, unsorted: true, empty: true },
          offset: 0,
          paged: true,
          unpaged: false,
        },
        last: true,
        first: true,
        numberOfElements: 1,
        size: 10,
        number: 0,
        empty: false,
      };

      mockAxiosInstance.get.mockResolvedValue({ data: mockOrders });

      const result = await apiClient.getMyOrders(0, 10);

      expect(result).toEqual(mockOrders);
      expect(mockAxiosInstance.get).toHaveBeenCalledWith('/orders/my-orders', {
        params: { page: 0, size: 10 }
      });
    });
  });

  describe('Users (Admin)', () => {
    it('should fetch all users successfully', async () => {
      const mockUsers = [
        {
          id: 1,
          username: 'admin',
          email: 'admin@example.com',
          firstName: 'Admin',
          lastName: 'User',
          phone: '123-456-7890',
          address: '123 Admin St',
          role: 'ADMIN' as const,
          createdAt: '2023-01-01T00:00:00Z',
          updatedAt: '2023-01-01T00:00:00Z',
        },
      ];

      mockAxiosInstance.get.mockResolvedValue({ data: mockUsers });

      const result = await apiClient.getAllUsers();

      expect(result).toEqual(mockUsers);
      expect(mockAxiosInstance.get).toHaveBeenCalledWith('/users');
    });
  });

  describe('Token Management', () => {
    it('should set auth token', () => {
      apiClient.setAuthToken('new-token');
      expect(mockLocalStorage.setItem).toHaveBeenCalledWith('token', 'new-token');
    });

    it('should remove auth token', () => {
      apiClient.removeAuthToken();
      expect(mockLocalStorage.removeItem).toHaveBeenCalledWith('token');
      expect(mockLocalStorage.removeItem).toHaveBeenCalledWith('user');
    });

    it('should get auth token', () => {
      mockLocalStorage.getItem.mockReturnValue('stored-token');
      const token = apiClient.getAuthToken();
      expect(token).toBe('stored-token');
    });

    it('should check authentication status', () => {
      mockLocalStorage.getItem.mockReturnValue('token');
      expect(apiClient.isAuthenticated()).toBe(true);

      mockLocalStorage.getItem.mockReturnValue(null);
      expect(apiClient.isAuthenticated()).toBe(false);
    });
  });
});

describe('handleApiError', () => {
  it('should handle API error with response data', () => {
    const mockError = {
      response: {
        data: {
          error: 'Validation Error',
          message: 'Invalid input',
          details: { field: 'email' },
        },
      },
    } as any;

    const result = handleApiError(mockError);

    expect(result).toEqual({
      error: 'Validation Error',
      message: 'Invalid input',
      details: { field: 'email' },
    });
  });

  it('should handle network error', () => {
    const mockError = {
      message: 'Network Error',
    } as any;

    const result = handleApiError(mockError);

    expect(result).toEqual({
      error: 'Network Error',
      message: 'Network Error',
    });
  });

  it('should handle error without message', () => {
    const mockError = {} as any;

    const result = handleApiError(mockError);

    expect(result).toEqual({
      error: 'Network Error',
      message: 'An unexpected error occurred',
    });
  });
});
