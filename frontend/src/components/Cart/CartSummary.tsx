import React, { useState } from 'react';
import {
  Paper,
  Typography,
  Button,
  TextField,
  Box,
  Divider,
  Alert,
} from '@mui/material';
import { ShoppingCart, LocalShipping } from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAppSelector, useAppDispatch } from '../../hooks';
import { createOrder } from '../../store/slices/orderSlice';
import { clearCart } from '../../store/slices/cartSlice';

const CartSummary: React.FC = () => {
  const navigate = useNavigate();
  const dispatch = useAppDispatch();
  const { items, totalAmount, totalItems } = useAppSelector((state) => state.cart);
  const { isLoading, error } = useAppSelector((state) => state.orders);
  const { isAuthenticated } = useAppSelector((state) => state.auth);

  const [shippingAddress, setShippingAddress] = useState('');
  const [notes, setNotes] = useState('');

  const handleCheckout = () => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }

    if (items.length === 0) {
      return;
    }

    const orderData = {
      orderItems: items.map(item => ({
        productId: item.product.id,
        quantity: item.quantity,
      })),
      shippingAddress: shippingAddress || undefined,
      notes: notes || undefined,
    };

    dispatch(createOrder(orderData)).then((result) => {
      if (createOrder.fulfilled.match(result)) {
        dispatch(clearCart());
        navigate('/orders');
      }
    });
  };

  if (items.length === 0) {
    return (
      <Paper sx={{ p: 3, textAlign: 'center' }}>
        <ShoppingCart sx={{ fontSize: 64, color: 'text.secondary', mb: 2 }} />
        <Typography variant="h6" color="text.secondary" gutterBottom>
          Your cart is empty
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          Add some products to get started
        </Typography>
        <Button
          variant="contained"
          onClick={() => navigate('/products')}
        >
          Browse Products
        </Button>
      </Paper>
    );
  }

  return (
    <Paper sx={{ p: 3 }}>
      <Typography variant="h6" gutterBottom>
        Order Summary
      </Typography>

      <Box sx={{ mb: 2 }}>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
          <Typography variant="body1">
            Items ({totalItems}):
          </Typography>
          <Typography variant="body1">
            ${totalAmount.toFixed(2)}
          </Typography>
        </Box>

        <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
          <Typography variant="body1">
            Shipping:
          </Typography>
          <Typography variant="body1">
            Free
          </Typography>
        </Box>

        <Divider sx={{ my: 1 }} />

        <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
          <Typography variant="h6">
            Total:
          </Typography>
          <Typography variant="h6" color="primary">
            ${totalAmount.toFixed(2)}
          </Typography>
        </Box>
      </Box>

      <Divider sx={{ my: 2 }} />

      <TextField
        fullWidth
        label="Shipping Address (Optional)"
        multiline
        rows={3}
        value={shippingAddress}
        onChange={(e) => setShippingAddress(e.target.value)}
        sx={{ mb: 2 }}
        placeholder="Enter your shipping address..."
      />

      <TextField
        fullWidth
        label="Order Notes (Optional)"
        multiline
        rows={2}
        value={notes}
        onChange={(e) => setNotes(e.target.value)}
        sx={{ mb: 2 }}
        placeholder="Any special instructions..."
      />

      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}

      <Button
        fullWidth
        variant="contained"
        size="large"
        startIcon={<LocalShipping />}
        onClick={handleCheckout}
        disabled={isLoading || !isAuthenticated}
      >
        {isLoading ? 'Processing...' : 'Proceed to Checkout'}
      </Button>

      {!isAuthenticated && (
        <Alert severity="info" sx={{ mt: 2 }}>
          Please login to proceed with checkout
        </Alert>
      )}
    </Paper>
  );
};

export default CartSummary;
