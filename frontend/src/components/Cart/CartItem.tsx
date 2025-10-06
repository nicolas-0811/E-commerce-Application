import React from 'react';
import {
  Card,
  CardContent,
  CardActions,
  Typography,
  Button,
  IconButton,
  Box,
  TextField,
  Grid,
} from '@mui/material';
import { Delete, Add, Remove } from '@mui/icons-material';
import { CartItem as CartItemType } from '../../types';
import { useAppDispatch } from '../../hooks';
import { updateQuantity, removeFromCart } from '../../store/slices/cartSlice';

interface CartItemProps {
  item: CartItemType;
}

const CartItemComponent: React.FC<CartItemProps> = ({ item }) => {
  const dispatch = useAppDispatch();

  const handleQuantityChange = (newQuantity: number) => {
    if (newQuantity >= 1) {
      dispatch(updateQuantity({ productId: item.product.id, quantity: newQuantity }));
    }
  };

  const handleRemove = () => {
    dispatch(removeFromCart(item.product.id));
  };

  const handleIncrement = () => {
    handleQuantityChange(item.quantity + 1);
  };

  const handleDecrement = () => {
    handleQuantityChange(item.quantity - 1);
  };

  return (
    <Card sx={{ mb: 2 }}>
      <CardContent>
        <Grid container spacing={2} alignItems="center">
          <Grid item xs={12} sm={3}>
            {item.product.imageUrl ? (
              <Box
                component="img"
                src={item.product.imageUrl}
                alt={item.product.name}
                sx={{
                  width: '100%',
                  height: 120,
                  objectFit: 'cover',
                  borderRadius: 1,
                }}
              />
            ) : (
              <Box
                sx={{
                  width: '100%',
                  height: 120,
                  backgroundColor: 'grey.100',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  borderRadius: 1,
                }}
              >
                <Typography variant="body2" color="text.secondary">
                  No Image
                </Typography>
              </Box>
            )}
          </Grid>

          <Grid item xs={12} sm={6}>
            <Typography variant="h6" gutterBottom>
              {item.product.name}
            </Typography>
            <Typography variant="body2" color="text.secondary" gutterBottom>
              {item.product.category}
            </Typography>
            <Typography variant="h6" color="primary">
              ${item.product.price.toFixed(2)}
            </Typography>
            <Typography variant="body2" color="text.secondary">
              Stock: {item.product.stockQuantity}
            </Typography>
          </Grid>

          <Grid item xs={12} sm={3}>
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 1 }}>
              <IconButton
                size="small"
                onClick={handleDecrement}
                disabled={item.quantity <= 1}
              >
                <Remove />
              </IconButton>
              <TextField
                size="small"
                value={item.quantity}
                onChange={(e) => {
                  const value = parseInt(e.target.value);
                  if (!isNaN(value) && value >= 1) {
                    handleQuantityChange(value);
                  }
                }}
                inputProps={{
                  min: 1,
                  max: item.product.stockQuantity,
                  style: { textAlign: 'center', width: 60 },
                }}
                type="number"
              />
              <IconButton
                size="small"
                onClick={handleIncrement}
                disabled={item.quantity >= item.product.stockQuantity}
              >
                <Add />
              </IconButton>
            </Box>
            <Typography variant="h6" color="primary">
              Total: ${(item.product.price * item.quantity).toFixed(2)}
            </Typography>
          </Grid>
        </Grid>
      </CardContent>

      <CardActions>
        <Button
          color="error"
          startIcon={<Delete />}
          onClick={handleRemove}
        >
          Remove
        </Button>
      </CardActions>
    </Card>
  );
};

export default CartItemComponent;
