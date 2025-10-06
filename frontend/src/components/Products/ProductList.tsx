import React, { useEffect } from 'react';
import {
  Grid,
  Typography,
  Box,
  CircularProgress,
  Alert,
  Pagination,
  Paper,
} from '@mui/material';
import { useAppSelector, useAppDispatch } from '../../hooks';
import { fetchProducts, setPage } from '../../store/slices/productSlice';
import ProductCard from './ProductCard';

const ProductList: React.FC = () => {
  const dispatch = useAppDispatch();
  const { products, isLoading, error, totalPages, currentPage, totalElements, filters } = useAppSelector(
    (state) => state.products
  );

  useEffect(() => {
    dispatch(fetchProducts(filters));
  }, [dispatch, filters]);

  const handlePageChange = (event: React.ChangeEvent<unknown>, page: number) => {
    dispatch(setPage(page - 1)); // MUI Pagination is 1-based, our API is 0-based
  };

  if (isLoading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="200px">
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

  if (!products || products.length === 0) {
    return (
      <Paper sx={{ p: 3, textAlign: 'center' }}>
        <Typography variant="h6" color="text.secondary">
          No products found
        </Typography>
        <Typography variant="body2" color="text.secondary">
          Try adjusting your filters or search criteria
        </Typography>
      </Paper>
    );
  }

  return (
    <Box>
      <Typography variant="h6" gutterBottom>
        Products ({totalElements} found)
      </Typography>
      
      <Grid container spacing={3}>
        {products?.map((product) => (
          <Grid item xs={12} sm={6} md={4} lg={3} key={product.id}>
            <ProductCard product={product} />
          </Grid>
        ))}
      </Grid>

      {totalPages > 1 && (
        <Box display="flex" justifyContent="center" mt={4}>
          <Pagination
            count={totalPages}
            page={currentPage + 1} // Convert to 1-based for MUI
            onChange={handlePageChange}
            color="primary"
            size="large"
          />
        </Box>
      )}
    </Box>
  );
};

export default ProductList;
