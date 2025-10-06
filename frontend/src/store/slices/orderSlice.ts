import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit';
import { Order, CreateOrderRequest, PaginatedResponse } from '../../types';
import { apiClient, handleApiError } from '../../utils/api';
import { AxiosError } from 'axios';

interface OrderState {
  orders: Order[];
  currentOrder: Order | null;
  totalPages: number;
  currentPage: number;
  totalElements: number;
  isLoading: boolean;
  error: string | null;
}

const initialState: OrderState = {
  orders: [],
  currentOrder: null,
  totalPages: 0,
  currentPage: 0,
  totalElements: 0,
  isLoading: false,
  error: null,
};

// Async thunks
export const createOrder = createAsyncThunk(
  'orders/createOrder',
  async (orderData: CreateOrderRequest, { rejectWithValue }) => {
    try {
      const response = await apiClient.createOrder(orderData);
      return response;
    } catch (error) {
      const apiError = handleApiError(error as AxiosError);
      return rejectWithValue(apiError.message || 'Failed to create order');
    }
  }
);

export const fetchMyOrders = createAsyncThunk(
  'orders/fetchMyOrders',
  async ({ page = 0, size = 10 }: { page?: number; size?: number } = {}, { rejectWithValue }) => {
    try {
      const response = await apiClient.getMyOrders(page, size);
      return response;
    } catch (error) {
      const apiError = handleApiError(error as AxiosError);
      return rejectWithValue(apiError.message || 'Failed to fetch orders');
    }
  }
);

export const fetchOrder = createAsyncThunk(
  'orders/fetchOrder',
  async (id: number, { rejectWithValue }) => {
    try {
      const response = await apiClient.getOrder(id);
      return response;
    } catch (error) {
      const apiError = handleApiError(error as AxiosError);
      return rejectWithValue(apiError.message || 'Failed to fetch order');
    }
  }
);

export const cancelOrder = createAsyncThunk(
  'orders/cancelOrder',
  async (id: number, { rejectWithValue }) => {
    try {
      await apiClient.cancelOrder(id);
      return id;
    } catch (error) {
      const apiError = handleApiError(error as AxiosError);
      return rejectWithValue(apiError.message || 'Failed to cancel order');
    }
  }
);

const orderSlice = createSlice({
  name: 'orders',
  initialState,
  reducers: {
    setPage: (state, action: PayloadAction<number>) => {
      state.currentPage = action.payload;
    },
    clearError: (state) => {
      state.error = null;
    },
    clearCurrentOrder: (state) => {
      state.currentOrder = null;
    },
  },
  extraReducers: (builder) => {
    builder
      // Create order
      .addCase(createOrder.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(createOrder.fulfilled, (state, action: PayloadAction<Order>) => {
        state.isLoading = false;
        state.currentOrder = action.payload;
        state.error = null;
      })
      .addCase(createOrder.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.payload as string;
      })
      // Fetch my orders
      .addCase(fetchMyOrders.pending, (state) => {
        // Only set loading to true if we don't have any orders yet (initial load)
        if (state.orders.length === 0) {
          state.isLoading = true;
        }
        state.error = null;
      })
      .addCase(fetchMyOrders.fulfilled, (state, action: PayloadAction<PaginatedResponse<Order>>) => {
        state.isLoading = false;
        state.orders = action.payload.content;
        state.totalPages = action.payload.totalPages;
        state.currentPage = action.payload.pageable?.pageNumber ?? 0;
        state.totalElements = action.payload.totalElements;
        state.error = null;
      })
      .addCase(fetchMyOrders.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.payload as string;
      })
      // Fetch single order
      .addCase(fetchOrder.pending, (state) => {
        // Only set loading to true if we don't have a current order yet (initial load)
        if (!state.currentOrder) {
          state.isLoading = true;
        }
        state.error = null;
      })
      .addCase(fetchOrder.fulfilled, (state, action: PayloadAction<Order>) => {
        state.isLoading = false;
        state.currentOrder = action.payload;
        state.error = null;
      })
      .addCase(fetchOrder.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.payload as string;
      })
      // Cancel order
      .addCase(cancelOrder.pending, (state) => {
        state.error = null;
      })
      .addCase(cancelOrder.fulfilled, (state, action: PayloadAction<number>) => {
        const orderId = action.payload;
        const order = state.orders.find(o => o.id === orderId);
        if (order) {
          order.status = 'CANCELLED';
        }
        if (state.currentOrder && state.currentOrder.id === orderId) {
          state.currentOrder.status = 'CANCELLED';
        }
        state.error = null;
      })
      .addCase(cancelOrder.rejected, (state, action) => {
        state.error = action.payload as string;
      });
  },
});

export const { setPage, clearError, clearCurrentOrder } = orderSlice.actions;
export default orderSlice.reducer;
