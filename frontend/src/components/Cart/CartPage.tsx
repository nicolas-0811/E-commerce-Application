import React from 'react';
import { Grid, Typography, Box } from '@mui/material';
import { useAppSelector } from '../../hooks';
import CartItemComponent from './CartItem';
import CartSummary from './CartSummary';

const CartPage: React.FC = () => {
  const { items } = useAppSelector((state) => state.cart);

  return (
    <Box>
      <Typography variant="h4" gutterBottom>
        Shopping Cart
      </Typography>

      {items.length > 0 ? (
        <Grid container spacing={3}>
          <Grid item xs={12} md={8}>
            <Box>
              <Typography variant="h6" gutterBottom>
                Cart Items ({items.length})
              </Typography>
              {items.map((item) => (
                <CartItemComponent key={item.product.id} item={item} />
              ))}
            </Box>
          </Grid>

          <Grid item xs={12} md={4}>
            <CartSummary />
          </Grid>
        </Grid>
      ) : (
        <Box sx={{ display: 'flex', justifyContent: 'center', mt: 4 }}>
          <Box sx={{ maxWidth: 400, width: '100%' }}>
            <CartSummary />
          </Box>
        </Box>
      )}
    </Box>
  );
};

export default CartPage;
