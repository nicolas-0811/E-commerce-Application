import React, { useEffect } from 'react';
import {
  Box,
  Paper,
  Typography,
  Button,
  Grid,
  Chip,
  Alert,
  CircularProgress,
  Divider,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
} from '@mui/material';
import { ArrowBack, Cancel, Refresh } from '@mui/icons-material';
import { useParams, useNavigate } from 'react-router-dom';
import { useAppSelector, useAppDispatch } from '../../hooks';
import { fetchOrder, clearCurrentOrder, cancelOrder } from '../../store/slices/orderSlice';

const OrderDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const dispatch = useAppDispatch();
  const { currentOrder, isLoading, error } = useAppSelector((state) => state.orders);

  useEffect(() => {
    if (id) {
      dispatch(fetchOrder(parseInt(id)));
      
      return () => {
        dispatch(clearCurrentOrder());
      };
    }

    return () => {
      dispatch(clearCurrentOrder());
    };
  }, [dispatch, id]);

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'PENDING':
        return 'warning';
      case 'CONFIRMED':
        return 'info';
      case 'SHIPPED':
        return 'primary';
      case 'DELIVERED':
        return 'success';
      case 'COMPLETED':
        return 'success';
      case 'CANCELLED':
        return 'error';
      default:
        return 'default';
    }
  };

  const handleCancelOrder = () => {
    if (currentOrder && window.confirm('Are you sure you want to cancel this order?')) {
      dispatch(cancelOrder(currentOrder.id));
    }
  };

  const handleRefresh = () => {
    if (id) {
      dispatch(fetchOrder(parseInt(id)));
    }
  };

  const canCancel = currentOrder && (currentOrder.status === 'PENDING' || currentOrder.status === 'CONFIRMED');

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

  if (!currentOrder) {
    return (
      <Alert severity="info" sx={{ mb: 2 }}>
        Order not found
      </Alert>
    );
  }

  return (
    <Box>
      <Box sx={{ display: 'flex', gap: 2, mb: 2 }}>
        <Button
          startIcon={<ArrowBack />}
          onClick={() => navigate(-1)}
        >
          Back to Orders
        </Button>
        <Button
          startIcon={<Refresh />}
          onClick={handleRefresh}
          variant="outlined"
        >
          Refresh Status
        </Button>
      </Box>

      <Paper sx={{ p: 3 }}>
        <Grid container spacing={3}>
          <Grid item xs={12} md={6}>
            <Typography variant="h4" gutterBottom>
              Order #{currentOrder.id}
            </Typography>
            
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 2 }}>
              <Typography variant="body1">
                Status:
              </Typography>
              <Chip
                label={currentOrder.status}
                color={getStatusColor(currentOrder.status) as any}
              />
              <Typography variant="caption" color="text.secondary">
                (Last updated: {new Date(currentOrder.updatedAt).toLocaleTimeString()})
              </Typography>
            </Box>

            <Typography variant="body1" gutterBottom>
              <strong>Order Date:</strong> {new Date(currentOrder.createdAt).toLocaleDateString()}
            </Typography>
            
            <Typography variant="body1" gutterBottom>
              <strong>Last Updated:</strong> {new Date(currentOrder.updatedAt).toLocaleDateString()}
            </Typography>

            <Typography variant="body1" gutterBottom>
              <strong>Total Amount:</strong> ${currentOrder.totalAmount.toFixed(2)}
            </Typography>

            {currentOrder.shippingAddress && (
              <Box sx={{ mt: 2 }}>
                <Typography variant="body1" gutterBottom>
                  <strong>Shipping Address:</strong>
                </Typography>
                <Typography variant="body2" sx={{ ml: 2 }}>
                  {currentOrder.shippingAddress}
                </Typography>
              </Box>
            )}

            {currentOrder.notes && (
              <Box sx={{ mt: 2 }}>
                <Typography variant="body1" gutterBottom>
                  <strong>Notes:</strong>
                </Typography>
                <Typography variant="body2" sx={{ ml: 2 }}>
                  {currentOrder.notes}
                </Typography>
              </Box>
            )}
          </Grid>

          <Grid item xs={12} md={6}>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
              <Typography variant="h6">
                Order Items
              </Typography>
              {canCancel && (
                <Button
                  color="error"
                  startIcon={<Cancel />}
                  onClick={handleCancelOrder}
                >
                  Cancel Order
                </Button>
              )}
            </Box>

            <TableContainer>
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>Product</TableCell>
                    <TableCell align="right">Quantity</TableCell>
                    <TableCell align="right">Unit Price</TableCell>
                    <TableCell align="right">Subtotal</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {currentOrder.orderItems.map((item) => (
                    <TableRow key={item.id}>
                      <TableCell>{item.productName}</TableCell>
                      <TableCell align="right">{item.quantity}</TableCell>
                      <TableCell align="right">${item.unitPrice.toFixed(2)}</TableCell>
                      <TableCell align="right">${item.subtotal.toFixed(2)}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>

            <Divider sx={{ my: 2 }} />

            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <Typography variant="h6">
                Total:
              </Typography>
              <Typography variant="h6" color="primary">
                ${currentOrder.totalAmount.toFixed(2)}
              </Typography>
            </Box>
          </Grid>
        </Grid>
      </Paper>
    </Box>
  );
};

export default OrderDetail;
