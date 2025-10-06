import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit';
import { Product, ProductFilters, PaginatedResponse } from '../../types';
import { apiClient, handleApiError } from '../../utils/api';
import { AxiosError } from 'axios';

interface ProductState {
  products: Product[];
  currentProduct: Product | null;
  categories: string[];
  totalPages: number;
  currentPage: number;
  totalElements: number;
  isLoading: boolean;
  error: string | null;
  filters: ProductFilters;
}

const initialState: ProductState = {
  products: [],
  currentProduct: null,
  categories: [],
  totalPages: 0,
  currentPage: 0,
  totalElements: 0,
  isLoading: false,
  error: null,
  filters: {
    page: 0,
    size: 10,
  },
};

// Async thunks
export const fetchProducts = createAsyncThunk(
  'products/fetchProducts',
  async (filters: ProductFilters = {}, { rejectWithValue }) => {
    try {
      const response = await apiClient.getProducts(filters);
      return response;
    } catch (error) {
      const apiError = handleApiError(error as AxiosError);
      return rejectWithValue(apiError.message || 'Failed to fetch products');
    }
  }
);

export const fetchProduct = createAsyncThunk(
  'products/fetchProduct',
  async (id: number, { rejectWithValue }) => {
    try {
      const response = await apiClient.getProduct(id);
      return response;
    } catch (error) {
      const apiError = handleApiError(error as AxiosError);
      return rejectWithValue(apiError.message || 'Failed to fetch product');
    }
  }
);

export const fetchCategories = createAsyncThunk(
  'products/fetchCategories',
  async (_, { rejectWithValue }) => {
    try {
      const response = await apiClient.getCategories();
      return response;
    } catch (error) {
      const apiError = handleApiError(error as AxiosError);
      return rejectWithValue(apiError.message || 'Failed to fetch categories');
    }
  }
);

const productSlice = createSlice({
  name: 'products',
  initialState,
  reducers: {
    setFilters: (state, action: PayloadAction<ProductFilters>) => {
      // Start with base pagination and replace with new filters
      state.filters = {
        page: 0,
        size: 10,
        ...action.payload,
      };
    },
    clearFilters: (state) => {
      state.filters = {
        page: 0,
        size: 10,
      };
    },
    setPage: (state, action: PayloadAction<number>) => {
      state.filters.page = action.payload;
    },
    clearError: (state) => {
      state.error = null;
    },
    clearCurrentProduct: (state) => {
      state.currentProduct = null;
    },
  },
  extraReducers: (builder) => {
    builder
      // Fetch products
      .addCase(fetchProducts.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(fetchProducts.fulfilled, (state, action: PayloadAction<PaginatedResponse<Product>>) => {
        state.isLoading = false;
        state.products = action.payload.content || [];
        state.totalPages = action.payload.totalPages;
        state.currentPage = action.payload.pageable?.pageNumber ?? 0;
        state.totalElements = action.payload.totalElements;
        state.error = null;
      })
      .addCase(fetchProducts.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.payload as string;
      })
      // Fetch single product
      .addCase(fetchProduct.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(fetchProduct.fulfilled, (state, action: PayloadAction<Product>) => {
        state.isLoading = false;
        state.currentProduct = action.payload;
        state.error = null;
      })
      .addCase(fetchProduct.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.payload as string;
      })
      // Fetch categories
      .addCase(fetchCategories.pending, (state) => {
        state.error = null;
      })
      .addCase(fetchCategories.fulfilled, (state, action: PayloadAction<string[]>) => {
        state.categories = action.payload;
        state.error = null;
      })
      .addCase(fetchCategories.rejected, (state, action) => {
        state.error = action.payload as string;
      });
  },
});

export const { setFilters, clearFilters, setPage, clearError, clearCurrentProduct } = productSlice.actions;
export default productSlice.reducer;
