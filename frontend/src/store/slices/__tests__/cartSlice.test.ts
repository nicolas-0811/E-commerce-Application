import cartReducer, { 
  addToCart, 
  removeFromCart, 
  updateQuantity, 
  clearCart, 
  loadCartFromStorage 
} from '../cartSlice';
import { CartItem, Product } from '../../../types';

describe('Cart Slice', () => {
  const initialState = {
    items: [],
    totalItems: 0,
    totalAmount: 0,
  };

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

  const mockProduct2: Product = {
    id: 2,
    name: 'Test Product 2',
    description: 'Test Description 2',
    price: 49.99,
    stockQuantity: 5,
    category: 'Electronics',
    imageUrl: 'test2.jpg',
    isActive: true,
    createdAt: '2023-01-01T00:00:00Z',
    updatedAt: '2023-01-01T00:00:00Z',
  };

  beforeEach(() => {
    jest.clearAllMocks();
  });

  describe('Initial State', () => {
    it('should return initial state', () => {
      expect(cartReducer(undefined, { type: 'unknown' })).toEqual(initialState);
    });
  });

  describe('addToCart', () => {
    it('should add new item to empty cart', () => {
      const action = addToCart({ product: mockProduct, quantity: 2 });
      const newState = cartReducer(initialState, action);

      expect(newState.items).toHaveLength(1);
      expect(newState.items[0]).toEqual({
        product: mockProduct,
        quantity: 2,
      });
      expect(newState.totalItems).toBe(2);
      expect(newState.totalAmount).toBeCloseTo(199.98, 2);
    });

    it('should add new item to existing cart', () => {
      const existingCart = {
        items: [{ product: mockProduct, quantity: 1 }],
        totalItems: 1,
        totalAmount: 99.99,
      };

      const action = addToCart({ product: mockProduct2, quantity: 3 });
      const newState = cartReducer(existingCart, action);

      expect(newState.items).toHaveLength(2);
      expect(newState.totalItems).toBe(4);
      expect(newState.totalAmount).toBeCloseTo(249.96, 2); // 99.99 + (49.99 * 3)
    });

    it('should increase quantity when adding existing product', () => {
      const existingCart = {
        items: [{ product: mockProduct, quantity: 1 }],
        totalItems: 1,
        totalAmount: 99.99,
      };

      const action = addToCart({ product: mockProduct, quantity: 2 });
      const newState = cartReducer(existingCart, action);

      expect(newState.items).toHaveLength(1);
      expect(newState.items[0].quantity).toBe(3);
      expect(newState.totalItems).toBe(3);
      expect(newState.totalAmount).toBeCloseTo(299.97, 2);
    });

    it('should handle zero quantity', () => {
      const action = addToCart({ product: mockProduct, quantity: 0 });
      const newState = cartReducer(initialState, action);

      expect(newState.items).toHaveLength(1);
      expect(newState.items[0].quantity).toBe(0);
      expect(newState.totalItems).toBe(0);
      expect(newState.totalAmount).toBeCloseTo(0, 2);
    });

    it('should handle negative quantity', () => {
      const action = addToCart({ product: mockProduct, quantity: -1 });
      const newState = cartReducer(initialState, action);

      expect(newState.items).toHaveLength(1);
      expect(newState.items[0].quantity).toBe(-1);
      expect(newState.totalItems).toBe(-1);
      expect(newState.totalAmount).toBeCloseTo(-99.99, 2);
    });
  });

  describe('removeFromCart', () => {
    it('should remove item from cart', () => {
      const existingCart = {
        items: [
          { product: mockProduct, quantity: 2 },
          { product: mockProduct2, quantity: 1 },
        ],
        totalItems: 3,
        totalAmount: 249.97,
      };

      const action = removeFromCart(1);
      const newState = cartReducer(existingCart, action);

      expect(newState.items).toHaveLength(1);
      expect(newState.items[0].product.id).toBe(2);
      expect(newState.totalItems).toBe(1);
      expect(newState.totalAmount).toBeCloseTo(49.99, 2);
    });

    it('should handle removing non-existent item', () => {
      const existingCart = {
        items: [{ product: mockProduct, quantity: 2 }],
        totalItems: 2,
        totalAmount: 199.98,
      };

      const action = removeFromCart(999);
      const newState = cartReducer(existingCart, action);

      expect(newState).toEqual(existingCart);
    });

    it('should handle removing from empty cart', () => {
      const action = removeFromCart(1);
      const newState = cartReducer(initialState, action);

      expect(newState).toEqual(initialState);
    });
  });

  describe('updateQuantity', () => {
    it('should update quantity of existing item', () => {
      const existingCart = {
        items: [{ product: mockProduct, quantity: 2 }],
        totalItems: 2,
        totalAmount: 199.98,
      };

      const action = updateQuantity({ productId: 1, quantity: 5 });
      const newState = cartReducer(existingCart, action);

      expect(newState.items[0].quantity).toBe(5);
      expect(newState.totalItems).toBe(5);
      expect(newState.totalAmount).toBeCloseTo(499.95, 2);
    });

    it('should remove item when quantity is set to 0', () => {
      const existingCart = {
        items: [
          { product: mockProduct, quantity: 2 },
          { product: mockProduct2, quantity: 1 },
        ],
        totalItems: 3,
        totalAmount: 249.97,
      };

      const action = updateQuantity({ productId: 1, quantity: 0 });
      const newState = cartReducer(existingCart, action);

      expect(newState.items).toHaveLength(1);
      expect(newState.items[0].product.id).toBe(2);
      expect(newState.totalItems).toBe(1);
      expect(newState.totalAmount).toBeCloseTo(49.99, 2);
    });

    it('should remove item when quantity is negative', () => {
      const existingCart = {
        items: [{ product: mockProduct, quantity: 2 }],
        totalItems: 2,
        totalAmount: 199.98,
      };

      const action = updateQuantity({ productId: 1, quantity: -1 });
      const newState = cartReducer(existingCart, action);

      expect(newState.items).toHaveLength(0);
      expect(newState.totalItems).toBe(0);
      expect(newState.totalAmount).toBeCloseTo(0, 2);
    });

    it('should handle updating non-existent item', () => {
      const existingCart = {
        items: [{ product: mockProduct, quantity: 2 }],
        totalItems: 2,
        totalAmount: 199.98,
      };

      const action = updateQuantity({ productId: 999, quantity: 5 });
      const newState = cartReducer(existingCart, action);

      expect(newState).toEqual(existingCart);
    });
  });

  describe('clearCart', () => {
    it('should clear all items from cart', () => {
      const existingCart = {
        items: [
          { product: mockProduct, quantity: 2 },
          { product: mockProduct2, quantity: 1 },
        ],
        totalItems: 3,
        totalAmount: 249.97,
      };

      const action = clearCart();
      const newState = cartReducer(existingCart, action);

      expect(newState).toEqual(initialState);
    });

    it('should handle clearing empty cart', () => {
      const action = clearCart();
      const newState = cartReducer(initialState, action);

      expect(newState).toEqual(initialState);
    });
  });

  describe('loadCartFromStorage', () => {
    it('should load cart items from storage', () => {
      const cartItems: CartItem[] = [
        { product: mockProduct, quantity: 2 },
        { product: mockProduct2, quantity: 1 },
      ];

      const action = loadCartFromStorage(cartItems);
      const newState = cartReducer(initialState, action);

      expect(newState.items).toEqual(cartItems);
      expect(newState.totalItems).toBe(3);
      expect(newState.totalAmount).toBeCloseTo(249.97, 2);
    });

    it('should handle loading empty cart', () => {
      const action = loadCartFromStorage([]);
      const newState = cartReducer(initialState, action);

      expect(newState).toEqual(initialState);
    });

    it('should recalculate totals when loading cart', () => {
      const existingCart = {
        items: [{ product: mockProduct, quantity: 1 }],
        totalItems: 1,
        totalAmount: 99.99,
      };

      const newCartItems: CartItem[] = [
        { product: mockProduct, quantity: 3 },
        { product: mockProduct2, quantity: 2 },
      ];

      const action = loadCartFromStorage(newCartItems);
      const newState = cartReducer(existingCart, action);

      expect(newState.items).toEqual(newCartItems);
      expect(newState.totalItems).toBe(5);
      expect(newState.totalAmount).toBeCloseTo(399.95, 2); // (99.99 * 3) + (49.99 * 2)
    });
  });

  describe('Total Calculations', () => {
    it('should calculate totals correctly with multiple items', () => {
      let state = cartReducer(initialState, addToCart({ product: mockProduct, quantity: 2 }));
      state = cartReducer(state, addToCart({ product: mockProduct2, quantity: 3 }));

      expect(state.totalItems).toBe(5);
      expect(state.totalAmount).toBeCloseTo(349.95, 2); // (99.99 * 2) + (49.99 * 3)
    });

    it('should handle price precision correctly', () => {
      const productWithDecimalPrice: Product = {
        ...mockProduct,
        price: 33.33,
      };

      const state = cartReducer(initialState, addToCart({ product: productWithDecimalPrice, quantity: 3 }));

      expect(state.totalAmount).toBeCloseTo(99.99, 2); // Should handle floating point precision
    });

    it('should recalculate totals when updating quantities', () => {
      let state = cartReducer(initialState, addToCart({ product: mockProduct, quantity: 2 }));
      state = cartReducer(state, addToCart({ product: mockProduct2, quantity: 1 }));
      
      // Update quantities
      state = cartReducer(state, updateQuantity({ productId: 1, quantity: 1 }));
      state = cartReducer(state, updateQuantity({ productId: 2, quantity: 4 }));

      expect(state.totalItems).toBe(5);
      expect(state.totalAmount).toBeCloseTo(299.95, 2); // (99.99 * 1) + (49.99 * 4)
    });
  });
});
