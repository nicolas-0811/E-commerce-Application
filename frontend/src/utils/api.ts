import axios, { AxiosInstance, AxiosResponse, AxiosError } from 'axios';
import { AuthResponse, UserRegistration, LoginRequest, Product, ProductFilters, Order, CreateOrderRequest, PaginatedResponse, ApiError, User } from '../types';

class ApiClient {
  private client: AxiosInstance;

  constructor() {
    this.client = axios.create({
      baseURL: process.env.REACT_APP_API_URL || 'http://localhost:8080/api',
      headers: {
        'Content-Type': 'application/json',
      },
    });

    // Request interceptor to add auth token
    this.client.interceptors.request.use(
      (config) => {
        const token = localStorage.getItem('token');
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
      },
      (error) => {
        return Promise.reject(error);
      }
    );

    // Response interceptor to handle errors
    this.client.interceptors.response.use(
      (response) => response,
      (error: AxiosError) => {
        if (error.response?.status === 401) {
          // Token expired or invalid
          localStorage.removeItem('token');
          localStorage.removeItem('user');
          window.location.href = '/login';
        }
        return Promise.reject(error);
      }
    );
  }

  // Auth API
  async login(credentials: LoginRequest): Promise<AuthResponse> {
    const response: AxiosResponse<AuthResponse> = await this.client.post('/auth/signin', credentials);
    return response.data;
  }

  async register(userData: UserRegistration): Promise<string> {
    const response: AxiosResponse<string> = await this.client.post('/auth/signup', userData);
    return response.data;
  }

  // Product API
  async getProducts(filters?: ProductFilters): Promise<PaginatedResponse<Product>> {
    // Use search endpoint if any meaningful filters are provided, otherwise use regular products endpoint
    const hasFilters = filters && (
      (filters.name && filters.name.trim() !== '') || 
      (filters.category && filters.category.trim() !== '') || 
      filters.minPrice || 
      filters.maxPrice
    );
    const endpoint = hasFilters ? '/products/search' : '/products';
    
    const response: AxiosResponse<PaginatedResponse<Product>> = await this.client.get(endpoint, {
      params: filters,
    });
    
    return response.data;
  }

  async getProduct(id: number): Promise<Product> {
    const response: AxiosResponse<Product> = await this.client.get(`/products/${id}`);
    return response.data;
  }

  async getCategories(): Promise<string[]> {
    const response: AxiosResponse<string[]> = await this.client.get('/products/categories');
    return response.data;
  }

  // Order API
  async createOrder(orderData: CreateOrderRequest): Promise<Order> {
    const response: AxiosResponse<Order> = await this.client.post('/orders', orderData);
    return response.data;
  }

  async getMyOrders(page: number = 0, size: number = 10): Promise<PaginatedResponse<Order>> {
    const response: AxiosResponse<PaginatedResponse<Order>> = await this.client.get('/orders/my-orders', {
      params: { page, size },
    });
    return response.data;
  }

  async getOrder(id: number): Promise<Order> {
    const response: AxiosResponse<Order> = await this.client.get(`/orders/${id}`);
    return response.data;
  }

  async cancelOrder(id: number): Promise<void> {
    await this.client.patch(`/orders/${id}/cancel`);
  }

  // User API (Admin only)
  async getAllUsers(): Promise<User[]> {
    const response: AxiosResponse<User[]> = await this.client.get('/users');
    return response.data;
  }

  // Utility methods
  setAuthToken(token: string): void {
    localStorage.setItem('token', token);
  }

  removeAuthToken(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  }

  getAuthToken(): string | null {
    return localStorage.getItem('token');
  }

  isAuthenticated(): boolean {
    return !!this.getAuthToken();
  }
}

export const apiClient = new ApiClient();

// Error handling utility
export const handleApiError = (error: AxiosError): ApiError => {
  if (error.response?.data) {
    return error.response.data as ApiError;
  }
  
  return {
    error: 'Network Error',
    message: error.message || 'An unexpected error occurred',
  };
};
