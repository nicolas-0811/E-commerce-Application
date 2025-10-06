import React from 'react';
import {
  Card,
  CardMedia,
  CardContent,
  CardActions,
  Typography,
  Button,
  Chip,
  Box
} from '@mui/material';
import { ShoppingCart, Visibility } from '@mui/icons-material';
import { Product } from '../../types';
import { useNavigate } from 'react-router-dom';
import { useAppDispatch } from '../../hooks';
import { addToCart } from '../../store/slices/cartSlice';

interface ProductCardProps {
  product: Product;
}

const ProductCard: React.FC<ProductCardProps> = ({ product }) => {
  const navigate = useNavigate();
  const dispatch = useAppDispatch();

  const handleAddToCart = () => {
    dispatch(addToCart({ product, quantity: 1 }));
  };

  const handleViewDetails = () => {
    navigate(`/products/${product.id}`);
  };

  return (
    <Card sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
      {product.imageUrl && (
        <CardMedia
          component="img"
          height="200"
          image={product.imageUrl}
          alt={product.name}
          sx={{ objectFit: 'cover' }}
        />
      )}
      
      <CardContent sx={{ flexGrow: 1 }}>
        <Typography gutterBottom variant="h6" component="h2" noWrap>
          {product.name}
        </Typography>
        
        <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
          {product.description?.substring(0, 100)}
          {product.description && product.description.length > 100 && '...'}
        </Typography>
        
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 1 }}>
          <Chip label={product.category} size="small" color="primary" />
          <Chip 
            label={product.isActive ? 'Available' : 'Unavailable'} 
            size="small" 
            color={product.isActive ? 'success' : 'default'} 
          />
        </Box>
        
        <Typography variant="h6" color="primary" sx={{ fontWeight: 'bold' }}>
          ${product.price.toFixed(2)}
        </Typography>
        
        <Typography variant="body2" color="text.secondary">
          Stock: {product.stockQuantity}
        </Typography>
      </CardContent>
      
      <CardActions>
        <Button
          size="small"
          startIcon={<Visibility />}
          onClick={handleViewDetails}
        >
          View Details
        </Button>
        <Button
          size="small"
          startIcon={<ShoppingCart />}
          onClick={handleAddToCart}
          disabled={!product.isActive || product.stockQuantity === 0}
          color="primary"
        >
          Add to Cart
        </Button>
      </CardActions>
    </Card>
  );
};

export default ProductCard;
