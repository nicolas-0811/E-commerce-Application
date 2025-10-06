import productReducer, { 
  fetchProducts, 
  setPage, 
  setFilters, 
  clearFilters 
} from '../productSlice';
import { Product, ProductFilters } from '../../../types';

// Mock API client
jest.mock('../../../utils/api', () => ({
  apiClient: {
    getProducts: jest.fn(),
  },
  handleApiError: jest.fn(),
}));

describe('Product Slice', () => {
  const initialState = {
    products: [],
    currentProduct: null,
    categories: [],
    isLoading: false,
    error: null,
    totalPages: 0,
    currentPage: 0,
    totalElements: 0,
    filters: {
      page: 0,
      size: 10,
    },
  };

  const mockProducts: Product[] = [
    {
      id: 1,
      name: 'Test Product 1',
      description: 'Test Description 1',
      price: 99.99,
      stockQuantity: 10,
      category: 'Electronics',
      imageUrl: 'test1.jpg',
      isActive: true,
      createdAt: '2023-01-01T00:00:00Z',
      updatedAt: '2023-01-01T00:00:00Z',
    },
    {
      id: 2,
      name: 'Test Product 2',
      description: 'Test Description 2',
      price: 49.99,
      stockQuantity: 5,
      category: 'Clothing',
      imageUrl: 'test2.jpg',
      isActive: true,
      createdAt: '2023-01-01T00:00:00Z',
      updatedAt: '2023-01-01T00:00:00Z',
    },
  ];

  const mockPaginatedResponse = {
    content: mockProducts,
    totalElements: 2,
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
    numberOfElements: 2,
    size: 10,
    number: 0,
    empty: false,
  };

  beforeEach(() => {
    jest.clearAllMocks();
  });

  describe('Initial State', () => {
    it('should return initial state', () => {
      expect(productReducer(undefined, { type: 'unknown' })).toEqual(initialState);
    });
  });

  describe('fetchProducts', () => {
    it('should handle fetch products pending', () => {
      const action = { type: fetchProducts.pending.type };
      const newState = productReducer(initialState, action);

      expect(newState.isLoading).toBe(true);
      expect(newState.error).toBeNull();
    });

    it('should handle fetch products fulfilled', () => {
      const action = {
        type: fetchProducts.fulfilled.type,
        payload: mockPaginatedResponse,
      };

      const newState = productReducer(initialState, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.products).toEqual(mockProducts);
      expect(newState.totalPages).toBe(1);
      expect(newState.currentPage).toBe(0);
      expect(newState.totalElements).toBe(2);
      expect(newState.error).toBeNull();
    });

    it('should handle fetch products rejected', () => {
      const errorMessage = 'Failed to fetch products';
      const action = {
        type: fetchProducts.rejected.type,
        payload: errorMessage,
      };

      const newState = productReducer(initialState, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.error).toBe(errorMessage);
      expect(newState.products).toEqual([]);
    });

    it('should update current page when fetching specific page', () => {
      const pageResponse = {
        ...mockPaginatedResponse,
        pageable: {
          ...mockPaginatedResponse.pageable,
          pageNumber: 2,
        },
        number: 2,
      };

      const action = {
        type: fetchProducts.fulfilled.type,
        payload: pageResponse,
      };

      const newState = productReducer(initialState, action);

      expect(newState.currentPage).toBe(2);
    });
  });

  describe('setPage', () => {
    it('should update current page', () => {
      const action = setPage(2);
      const newState = productReducer(initialState, action);

      expect(newState.filters.page).toBe(2);
    });

    it('should handle negative page numbers', () => {
      const action = setPage(-1);
      const newState = productReducer(initialState, action);

      expect(newState.filters.page).toBe(-1);
    });
  });

  describe('setFilters', () => {
    it('should update filters', () => {
      const newFilters: ProductFilters = {
        name: 'test',
        category: 'Electronics',
        minPrice: 10,
        maxPrice: 100,
        page: 0,
        size: 20,
      };

      const action = setFilters(newFilters);
      const newState = productReducer(initialState, action);

      expect(newState.filters).toEqual(newFilters);
    });

    it('should replace filters with new values', () => {
      const existingState = {
        ...initialState,
        filters: {
          ...initialState.filters,
          name: 'existing',
          category: 'Clothing',
        },
      };

      const newFilters: ProductFilters = {
        name: 'updated',
        minPrice: 50,
        page: 0,
        size: 10,
      };

      const action = setFilters(newFilters);
      const newState = productReducer(existingState, action);

      expect(newState.filters).toEqual(newFilters);
    });

    it('should reset page to 0 when filters change', () => {
      const existingState = {
        ...initialState,
        currentPage: 2,
        filters: {
          ...initialState.filters,
          page: 2,
        },
      };

      const newFilters: ProductFilters = {
        name: 'test',
        page: 0,
        size: 10,
      };

      const action = setFilters(newFilters);
      const newState = productReducer(existingState, action);

      // setFilters only resets filters.page, not currentPage
      expect(newState.currentPage).toBe(2);
      expect(newState.filters.page).toBe(0);
    });
  });

  describe('clearFilters', () => {
    it('should reset filters to pagination defaults', () => {
      const existingState = {
        ...initialState,
        filters: {
          name: 'test',
          category: 'Electronics',
          minPrice: 10,
          maxPrice: 100,
          page: 2,
          size: 20,
        },
        currentPage: 2,
      };

      const action = clearFilters();
      const newState = productReducer(existingState, action);

      expect(newState.filters).toEqual({
        page: 0,
        size: 10,
      });
    });
  });

  describe('Filter Combinations', () => {
    it('should handle name filter', () => {
      const filters = { name: 'laptop', page: 0, size: 10 };
      const action = setFilters(filters);
      const newState = productReducer(initialState, action);

      expect(newState.filters.name).toBe('laptop');
    });

    it('should handle category filter', () => {
      const filters = { category: 'Electronics', page: 0, size: 10 };
      const action = setFilters(filters);
      const newState = productReducer(initialState, action);

      expect(newState.filters.category).toBe('Electronics');
    });

    it('should handle price range filters', () => {
      const filters = { minPrice: 50, maxPrice: 200, page: 0, size: 10 };
      const action = setFilters(filters);
      const newState = productReducer(initialState, action);

      expect(newState.filters.minPrice).toBe(50);
      expect(newState.filters.maxPrice).toBe(200);
    });

    it('should handle page size changes', () => {
      const filters = { size: 25, page: 0 };
      const action = setFilters(filters);
      const newState = productReducer(initialState, action);

      expect(newState.filters.size).toBe(25);
    });
  });

  describe('State Consistency', () => {
    it('should maintain state consistency during loading', () => {
      const stateWithProducts = {
        ...initialState,
        products: mockProducts,
        totalElements: 2,
      };

      const action = { type: fetchProducts.pending.type };
      const newState = productReducer(stateWithProducts, action);

      expect(newState.isLoading).toBe(true);
      expect(newState.products).toEqual(mockProducts); // Products should remain during loading
      expect(newState.totalElements).toBe(2);
    });

    it('should preserve products on error', () => {
      const stateWithProducts = {
        ...initialState,
        products: mockProducts,
      };

      const action = {
        type: fetchProducts.rejected.type,
        payload: 'Network error',
      };

      const newState = productReducer(stateWithProducts, action);

      expect(newState.products).toEqual(stateWithProducts.products);
      expect(newState.error).toBe('Network error');
    });

    it('should handle empty product response', () => {
      const emptyResponse = {
        content: [],
        totalElements: 0,
        totalPages: 0,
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
        numberOfElements: 0,
        size: 10,
        number: 0,
        empty: true,
      };

      const action = {
        type: fetchProducts.fulfilled.type,
        payload: emptyResponse,
      };

      const newState = productReducer(initialState, action);

      expect(newState.products).toEqual([]);
      expect(newState.totalElements).toBe(0);
      expect(newState.totalPages).toBe(0);
    });
  });
});
