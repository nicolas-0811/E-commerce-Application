import React, { useEffect, useState } from 'react';
import {
  Box,
  Paper,
  Typography,
  Button,
  Grid,
  CardMedia,
  Chip,
  Alert,
  CircularProgress,
  TextField,
  Divider,
} from '@mui/material';
import { ShoppingCart, ArrowBack } from '@mui/icons-material';
import { useParams, useNavigate } from 'react-router-dom';
import { useAppSelector, useAppDispatch } from '../../hooks';
import { fetchProduct, clearCurrentProduct } from '../../store/slices/productSlice';
import { addToCart } from '../../store/slices/cartSlice';

const ProductDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const dispatch = useAppDispatch();
  const { currentProduct, isLoading, error } = useAppSelector((state) => state.products);
  
  const [quantity, setQuantity] = useState(1);

  useEffect(() => {
    if (id) {
      dispatch(fetchProduct(parseInt(id)));
    }

    return () => {
      dispatch(clearCurrentProduct());
    };
  }, [dispatch, id]);

  const handleAddToCart = () => {
    if (currentProduct) {
      dispatch(addToCart({ product: currentProduct, quantity }));
    }
  };

  const handleQuantityChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    const value = parseInt(event.target.value);
    if (value >= 1 && value <= (currentProduct?.stockQuantity || 0)) {
      setQuantity(value);
    }
  };

  if (isLoading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="400px">
        <CircularProgress />
      </Box>
    );
  }

  if (error) {
    return (
      <Alert severity="error" sx={{ mb: 2 }}>
        {error}
      </Alert>
    );
  }

  if (!currentProduct) {
    return (
      <Alert severity="info" sx={{ mb: 2 }}>
        Product not found
      </Alert>
    );
  }

  return (
    <Box>
      <Button
        startIcon={<ArrowBack />}
        onClick={() => navigate(-1)}
        sx={{ mb: 2 }}
      >
        Back
      </Button>

      <Paper sx={{ p: 3 }}>
        <Grid container spacing={3}>
          <Grid item xs={12} md={6}>
            {currentProduct.imageUrl ? (
              <CardMedia
                component="img"
                height="400"
                image={currentProduct.imageUrl}
                alt={currentProduct.name}
                sx={{ objectFit: 'cover', borderRadius: 1 }}
              />
            ) : (
              <Box
                sx={{
                  height: 400,
                  backgroundColor: 'grey.100',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  borderRadius: 1,
                }}
              >
                <Typography variant="h6" color="text.secondary">
                  No Image Available
                </Typography>
              </Box>
            )}
          </Grid>

          <Grid item xs={12} md={6}>
            <Box sx={{ display: 'flex', flexDirection: 'column', height: '100%' }}>
              <Typography variant="h4" gutterBottom>
                {currentProduct.name}
              </Typography>

              <Box sx={{ display: 'flex', gap: 1, mb: 2 }}>
                <Chip label={currentProduct.category} color="primary" />
                <Chip
                  label={currentProduct.isActive ? 'Available' : 'Unavailable'}
                  color={currentProduct.isActive ? 'success' : 'default'}
                />
              </Box>

              <Typography variant="h5" color="primary" sx={{ fontWeight: 'bold', mb: 2 }}>
                ${currentProduct.price.toFixed(2)}
              </Typography>

              <Typography variant="body1" sx={{ mb: 2, flexGrow: 1 }}>
                {currentProduct.description || 'No description available.'}
              </Typography>

              <Divider sx={{ my: 2 }} />

              <Box sx={{ mb: 2 }}>
                <Typography variant="body2" color="text.secondary">
                  Stock: {currentProduct.stockQuantity} units
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  Added: {new Date(currentProduct.createdAt).toLocaleDateString()}
                </Typography>
              </Box>

              {currentProduct.isActive && currentProduct.stockQuantity > 0 && (
                <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 2 }}>
                  <TextField
                    label="Quantity"
                    type="number"
                    value={quantity}
                    onChange={handleQuantityChange}
                    inputProps={{
                      min: 1,
                      max: currentProduct.stockQuantity,
                    }}
                    sx={{ width: 100 }}
                  />
                  <Button
                    variant="contained"
                    startIcon={<ShoppingCart />}
                    onClick={handleAddToCart}
                    size="large"
                    disabled={quantity > currentProduct.stockQuantity}
                  >
                    Add to Cart
                  </Button>
                </Box>
              )}

              {(!currentProduct.isActive || currentProduct.stockQuantity === 0) && (
                <Alert severity="warning" sx={{ mt: 2 }}>
                  This product is currently unavailable
                </Alert>
              )}
            </Box>
          </Grid>
        </Grid>
      </Paper>
    </Box>
  );
};

export default ProductDetail;
