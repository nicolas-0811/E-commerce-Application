import React from 'react';
import {
  Card,
  CardContent,
  CardActions,
  Typography,
  Button,
  Chip,
  Box,
  Grid,
  Divider,
} from '@mui/material';
import { Visibility, Cancel } from '@mui/icons-material';
import { Order } from '../../types';
import { useNavigate } from 'react-router-dom';
import { useAppDispatch } from '../../hooks';
import { cancelOrder } from '../../store/slices/orderSlice';

interface OrderCardProps {
  order: Order;
}

const OrderCard: React.FC<OrderCardProps> = ({ order }) => {
  const navigate = useNavigate();
  const dispatch = useAppDispatch();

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

  const handleViewDetails = () => {
    navigate(`/orders/${order.id}`);
  };

  const handleCancelOrder = () => {
    if (window.confirm('Are you sure you want to cancel this order?')) {
      dispatch(cancelOrder(order.id));
    }
  };

  const canCancel = order.status === 'PENDING' || order.status === 'CONFIRMED';

  return (
    <Card sx={{ mb: 2 }}>
      <CardContent>
        <Grid container spacing={2}>
          <Grid item xs={12} sm={6}>
            <Typography variant="h6" gutterBottom>
              Order #{order.id}
            </Typography>
            <Typography variant="body2" color="text.secondary" gutterBottom>
              Placed on {new Date(order.createdAt).toLocaleDateString()}
            </Typography>
            <Typography variant="body2" color="text.secondary">
              Updated on {new Date(order.updatedAt).toLocaleDateString()}
            </Typography>
          </Grid>

          <Grid item xs={12} sm={6}>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 1 }}>
              <Typography variant="h6" color="primary">
                ${order.totalAmount.toFixed(2)}
              </Typography>
              <Chip
                label={order.status}
                color={getStatusColor(order.status) as any}
                size="small"
              />
            </Box>
            <Typography variant="body2" color="text.secondary">
              {order.orderItems.length} item{order.orderItems.length !== 1 ? 's' : ''}
            </Typography>
          </Grid>

          <Grid item xs={12}>
            <Divider sx={{ my: 1 }} />
            <Typography variant="body2" color="text.secondary" gutterBottom>
              Items:
            </Typography>
            <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1 }}>
              {order.orderItems.map((item, index) => (
                <Typography key={index} variant="body2" sx={{ mr: 2 }}>
                  {item.productName} (x{item.quantity})
                </Typography>
              ))}
            </Box>
          </Grid>

          {order.shippingAddress && (
            <Grid item xs={12}>
              <Typography variant="body2" color="text.secondary" gutterBottom>
                Shipping Address:
              </Typography>
              <Typography variant="body2">
                {order.shippingAddress}
              </Typography>
            </Grid>
          )}

          {order.notes && (
            <Grid item xs={12}>
              <Typography variant="body2" color="text.secondary" gutterBottom>
                Notes:
              </Typography>
              <Typography variant="body2">
                {order.notes}
              </Typography>
            </Grid>
          )}
        </Grid>
      </CardContent>

      <CardActions>
        <Button
          size="small"
          startIcon={<Visibility />}
          onClick={handleViewDetails}
        >
          View Details
        </Button>
        {canCancel && (
          <Button
            size="small"
            color="error"
            startIcon={<Cancel />}
            onClick={handleCancelOrder}
          >
            Cancel Order
          </Button>
        )}
      </CardActions>
    </Card>
  );
};

export default OrderCard;
