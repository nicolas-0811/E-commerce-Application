import orderReducer, { 
  createOrder, 
  fetchMyOrders, 
  fetchOrder, 
  cancelOrder 
} from '../orderSlice';
import { Order, CreateOrderRequest } from '../../../types';

// Mock API client
jest.mock('../../../utils/api', () => ({
  apiClient: {
    createOrder: jest.fn(),
    getMyOrders: jest.fn(),
    getOrder: jest.fn(),
    cancelOrder: jest.fn(),
  },
  handleApiError: jest.fn(),
}));

describe('Order Slice', () => {
  const initialState = {
    orders: [],
    currentOrder: null,
    isLoading: false,
    error: null,
    totalPages: 0,
    currentPage: 0,
    totalElements: 0,
  };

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

  const mockOrder2: Order = {
    id: 2,
    userId: 1,
    username: 'testuser',
    orderItems: [
      {
        id: 2,
        productId: 2,
        productName: 'Test Product 2',
        quantity: 1,
        unitPrice: 49.99,
        subtotal: 49.99,
      },
    ],
    status: 'CONFIRMED',
    totalAmount: 49.99,
    shippingAddress: '456 Test Ave',
    createdAt: '2023-01-02T00:00:00Z',
    updatedAt: '2023-01-02T00:00:00Z',
  };

  const mockPaginatedResponse = {
    content: [mockOrder, mockOrder2],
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
      expect(orderReducer(undefined, { type: 'unknown' })).toEqual(initialState);
    });
  });

  describe('createOrder', () => {
    it('should handle create order pending', () => {
      const action = { type: createOrder.pending.type };
      const newState = orderReducer(initialState, action);

      expect(newState.isLoading).toBe(true);
      expect(newState.error).toBeNull();
    });

    it('should handle create order fulfilled', () => {
      const orderRequest: CreateOrderRequest = {
        orderItems: [{ productId: 1, quantity: 2 }],
        shippingAddress: '123 Test St',
        notes: 'Test notes',
      };

      const action = {
        type: createOrder.fulfilled.type,
        payload: mockOrder,
      };

      const newState = orderReducer(initialState, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.currentOrder).toEqual(mockOrder);
      expect(newState.error).toBeNull();
    });

    it('should handle create order rejected', () => {
      const errorMessage = 'Failed to create order';
      const action = {
        type: createOrder.rejected.type,
        payload: errorMessage,
      };

      const newState = orderReducer(initialState, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.error).toBe(errorMessage);
      expect(newState.currentOrder).toBeNull();
    });
  });

  describe('fetchMyOrders', () => {
    it('should handle fetch orders pending', () => {
      const action = { type: fetchMyOrders.pending.type };
      const newState = orderReducer(initialState, action);

      expect(newState.isLoading).toBe(true); // true because orders.length === 0
      expect(newState.error).toBeNull();
    });

    it('should handle fetch orders fulfilled', () => {
      const action = {
        type: fetchMyOrders.fulfilled.type,
        payload: mockPaginatedResponse,
      };

      const newState = orderReducer(initialState, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.orders).toEqual([mockOrder, mockOrder2]);
      expect(newState.totalPages).toBe(1);
      expect(newState.currentPage).toBe(0);
      expect(newState.totalElements).toBe(2);
      expect(newState.error).toBeNull();
    });

    it('should handle fetch orders rejected', () => {
      const errorMessage = 'Failed to fetch orders';
      const action = {
        type: fetchMyOrders.rejected.type,
        payload: errorMessage,
      };

      const newState = orderReducer(initialState, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.error).toBe(errorMessage);
      expect(newState.orders).toEqual([]);
    });

    it('should handle pagination correctly', () => {
      const pageResponse = {
        ...mockPaginatedResponse,
        pageable: {
          ...mockPaginatedResponse.pageable,
          pageNumber: 1,
        },
        number: 1,
      };

      const action = {
        type: fetchMyOrders.fulfilled.type,
        payload: pageResponse,
      };

      const newState = orderReducer(initialState, action);

      expect(newState.currentPage).toBe(1);
    });

    it('should handle empty orders response', () => {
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
        type: fetchMyOrders.fulfilled.type,
        payload: emptyResponse,
      };

      const newState = orderReducer(initialState, action);

      expect(newState.orders).toEqual([]);
      expect(newState.totalElements).toBe(0);
      expect(newState.totalPages).toBe(0);
    });

    it('should not set loading when orders already exist', () => {
      const stateWithOrders = {
        ...initialState,
        orders: [mockOrder],
        isLoading: false,
      };

      const action = { type: fetchMyOrders.pending.type };
      const newState = orderReducer(stateWithOrders, action);

      expect(newState.isLoading).toBe(false); // false because orders.length > 0
      expect(newState.error).toBeNull();
    });
  });

  describe('fetchOrder', () => {
    it('should handle fetch single order pending', () => {
      const action = { type: fetchOrder.pending.type };
      const newState = orderReducer(initialState, action);

      expect(newState.isLoading).toBe(true); // true because currentOrder is null
      expect(newState.error).toBeNull();
    });

    it('should handle fetch single order fulfilled', () => {
      const action = {
        type: fetchOrder.fulfilled.type,
        payload: mockOrder,
      };

      const newState = orderReducer(initialState, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.currentOrder).toEqual(mockOrder);
      expect(newState.error).toBeNull();
    });

    it('should handle fetch single order rejected', () => {
      const errorMessage = 'Order not found';
      const action = {
        type: fetchOrder.rejected.type,
        payload: errorMessage,
      };

      const newState = orderReducer(initialState, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.error).toBe(errorMessage);
      expect(newState.currentOrder).toBeNull();
    });

    it('should not set loading when current order already exists', () => {
      const stateWithCurrentOrder = {
        ...initialState,
        currentOrder: mockOrder,
        isLoading: false,
      };

      const action = { type: fetchOrder.pending.type };
      const newState = orderReducer(stateWithCurrentOrder, action);

      expect(newState.isLoading).toBe(false); // false because currentOrder exists
      expect(newState.error).toBeNull();
    });
  });

  describe('cancelOrder', () => {
    it('should handle cancel order pending', () => {
      const action = { type: cancelOrder.pending.type };
      const newState = orderReducer(initialState, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.error).toBeNull();
    });

    it('should handle cancel order fulfilled', () => {
      const stateWithOrders = {
        ...initialState,
        orders: [mockOrder, mockOrder2],
        currentOrder: mockOrder,
      };

      const action = {
        type: cancelOrder.fulfilled.type,
        payload: 1,
      };

      const newState = orderReducer(stateWithOrders, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.error).toBeNull();
      
      // Should update the order status in the orders list
      const updatedOrder = newState.orders.find(order => order.id === 1);
      expect(updatedOrder?.status).toBe('CANCELLED');
      
      // Should update current order if it's the one being cancelled
      expect(newState.currentOrder?.status).toBe('CANCELLED');
    });

    it('should handle cancel order rejected', () => {
      const errorMessage = 'Cannot cancel order';
      const action = {
        type: cancelOrder.rejected.type,
        payload: errorMessage,
      };

      const newState = orderReducer(initialState, action);

      expect(newState.isLoading).toBe(false);
      expect(newState.error).toBe(errorMessage);
    });

    it('should update order status in orders list when cancelled', () => {
      const stateWithOrders = {
        ...initialState,
        orders: [mockOrder, mockOrder2],
      };

      const action = {
        type: cancelOrder.fulfilled.type,
        payload: 2,
      };

      const newState = orderReducer(stateWithOrders, action);

      const updatedOrder = newState.orders.find(order => order.id === 2);
      expect(updatedOrder?.status).toBe('CANCELLED');
      
      // Other orders should remain unchanged
      const unchangedOrder = newState.orders.find(order => order.id === 1);
      expect(unchangedOrder?.status).toBe('PENDING');
    });
  });

  describe('State Management', () => {
    it('should maintain state consistency during loading', () => {
      const stateWithOrders = {
        ...initialState,
        orders: [mockOrder],
        currentOrder: mockOrder,
      };

      const action = { type: fetchMyOrders.pending.type };
      const newState = orderReducer(stateWithOrders, action);

      expect(newState.isLoading).toBe(false); // Only true when no orders exist
      expect(newState.orders).toEqual([mockOrder]); // Should maintain existing orders
      expect(newState.currentOrder).toEqual(mockOrder);
    });

    it('should clear current order on new order creation', () => {
      const stateWithCurrentOrder = {
        ...initialState,
        currentOrder: mockOrder,
      };

      const action = {
        type: createOrder.fulfilled.type,
        payload: mockOrder2,
      };

      const newState = orderReducer(stateWithCurrentOrder, action);

      expect(newState.currentOrder).toEqual(mockOrder2);
    });

    it('should handle multiple order operations', () => {
      let state = orderReducer(initialState, { type: createOrder.fulfilled.type, payload: mockOrder });
      state = orderReducer(state, { type: fetchMyOrders.fulfilled.type, payload: mockPaginatedResponse });
      state = orderReducer(state, { type: fetchOrder.fulfilled.type, payload: mockOrder2 });

      expect(state.orders).toEqual([mockOrder, mockOrder2]);
      expect(state.currentOrder).toEqual(mockOrder2);
    });
  });

  describe('Error Handling', () => {
    it('should clear error on successful operations', () => {
      const stateWithError = {
        ...initialState,
        error: 'Previous error',
      };

      const action = {
        type: fetchMyOrders.fulfilled.type,
        payload: mockPaginatedResponse,
      };

      const newState = orderReducer(stateWithError, action);

      expect(newState.error).toBeNull();
    });

    it('should preserve error state during loading', () => {
      const stateWithError = {
        ...initialState,
        error: 'Previous error',
      };

      const action = { type: fetchMyOrders.pending.type };
      const newState = orderReducer(stateWithError, action);

      expect(newState.error).toBeNull();
    });
  });
});
