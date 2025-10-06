import React, { useEffect } from 'react';
import {
  Typography,
  Box,
  CircularProgress,
  Alert,
  Pagination,
  Paper,
} from '@mui/material';
import { useAppSelector, useAppDispatch } from '../../hooks';
import { fetchMyOrders, setPage } from '../../store/slices/orderSlice';
import OrderCard from './OrderCard';

const OrderList: React.FC = () => {
  const dispatch = useAppDispatch();
  const { orders, isLoading, error, totalPages, currentPage, totalElements } = useAppSelector(
    (state) => state.orders
  );

  useEffect(() => {
    dispatch(fetchMyOrders({ page: currentPage, size: 10 }));
  }, [dispatch, currentPage]);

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

  if (orders.length === 0) {
    return (
      <Paper sx={{ p: 3, textAlign: 'center' }}>
        <Typography variant="h6" color="text.secondary">
          No orders found
        </Typography>
        <Typography variant="body2" color="text.secondary">
          You haven't placed any orders yet
        </Typography>
      </Paper>
    );
  }

  return (
    <Box>
      <Typography variant="h6" gutterBottom>
        My Orders ({totalElements} total)
      </Typography>
      
      <Box>
        {orders.map((order) => (
          <OrderCard key={order.id} order={order} />
        ))}
      </Box>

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

export default OrderList;
