import { store } from '../store/store';
import { CartItem } from '../types';

export const saveCartToStorage = (cartItems: CartItem[]) => {
  try {
    localStorage.setItem('cart', JSON.stringify(cartItems));
  } catch (error) {
    console.error('Error saving cart to localStorage:', error);
  }
};

export const loadCartFromStorage = (): CartItem[] => {
  try {
    const savedCart = localStorage.getItem('cart');
    return savedCart ? JSON.parse(savedCart) : [];
  } catch (error) {
    console.error('Error loading cart from localStorage:', error);
    localStorage.removeItem('cart');
    return [];
  }
};

// Subscribe to cart changes and save to localStorage
export const initializeCartPersistence = () => {
  let previousCartItems: CartItem[] = [];

  store.subscribe(() => {
    const currentCartItems = store.getState().cart.items;
    
    if (currentCartItems !== previousCartItems) {
      saveCartToStorage(currentCartItems);
      previousCartItems = currentCartItems;
    }
  });
};
