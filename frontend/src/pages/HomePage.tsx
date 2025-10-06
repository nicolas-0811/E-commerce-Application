import React from 'react';
import {
  Box,
  Typography,
  Button,
  Container,
  Grid,
  Card,
  CardContent,
  CardActions,
} from '@mui/material';
import { ShoppingCart, Inventory, History, AdminPanelSettings } from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAppSelector } from '../hooks';

const HomePage: React.FC = () => {
  const navigate = useNavigate();
  const { isAuthenticated, user } = useAppSelector((state) => state.auth);

  const features = [
    {
      icon: <ShoppingCart sx={{ fontSize: 40 }} />,
      title: 'Shop Products',
      description: 'Browse our wide selection of products with advanced filtering options.',
      action: 'Browse Products',
      onClick: () => navigate('/products'),
    },
    {
      icon: <Inventory sx={{ fontSize: 40 }} />,
      title: 'Manage Cart',
      description: 'Add products to your cart and manage your shopping list.',
      action: 'View Cart',
      onClick: () => navigate('/cart'),
    },
    {
      icon: <History sx={{ fontSize: 40 }} />,
      title: 'Order History',
      description: 'Track your orders and view your purchase history.',
      action: 'View Orders',
      onClick: () => navigate('/orders'),
    },
    // Admin-only feature
    ...(user?.role === 'ADMIN' ? [{
      icon: <AdminPanelSettings sx={{ fontSize: 40 }} />,
      title: 'Manage Users',
      description: 'View and manage all registered users in the system.',
      action: 'Manage Users',
      onClick: () => navigate('/admin/users'),
    }] : []),
  ];

  return (
    <Container maxWidth="lg">
      <Box sx={{ textAlign: 'center', py: 8 }}>
        <Typography variant="h2" component="h1" gutterBottom>
          Welcome to E-commerce App
        </Typography>
        
        {isAuthenticated && user && (
          <Typography variant="h5" color="text.secondary" gutterBottom>
            Hello, {user.firstName}!
          </Typography>
        )}
        
        <Typography variant="h6" color="text.secondary" sx={{ mb: 4 }}>
          Your one-stop destination for online shopping
        </Typography>

        {!isAuthenticated && (
          <Box sx={{ mb: 4 }}>
            <Button
              variant="contained"
              size="large"
              sx={{ mr: 2 }}
              onClick={() => navigate('/login')}
            >
              Login
            </Button>
            <Button
              variant="outlined"
              size="large"
              onClick={() => navigate('/register')}
            >
              Register
            </Button>
          </Box>
        )}
      </Box>

      <Grid container spacing={4}>
        {features.map((feature, index) => {
          // For admin feature (4th item), center it by using offset columns
          const isAdminFeature = user?.role === 'ADMIN' && index === 3;
          
          if (isAdminFeature) {
            return (
              <React.Fragment key={index}>
                {/* Empty grid items to center the admin card */}
                <Grid item xs={0} md={4} />
                <Grid item xs={12} md={4}>
                  <Card sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
                    <CardContent sx={{ flexGrow: 1, textAlign: 'center' }}>
                      <Box sx={{ color: 'primary.main', mb: 2 }}>
                        {feature.icon}
                      </Box>
                      <Typography variant="h5" component="h2" gutterBottom>
                        {feature.title}
                      </Typography>
                      <Typography variant="body1" color="text.secondary">
                        {feature.description}
                      </Typography>
                    </CardContent>
                    <CardActions sx={{ justifyContent: 'center', pb: 2 }}>
                      <Button
                        variant="contained"
                        onClick={feature.onClick}
                        fullWidth
                      >
                        {feature.action}
                      </Button>
                    </CardActions>
                  </Card>
                </Grid>
                <Grid item xs={0} md={4} />
              </React.Fragment>
            );
          }
          
          return (
            <Grid item xs={12} md={4} key={index}>
              <Card sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
                <CardContent sx={{ flexGrow: 1, textAlign: 'center' }}>
                  <Box sx={{ color: 'primary.main', mb: 2 }}>
                    {feature.icon}
                  </Box>
                  <Typography variant="h5" component="h2" gutterBottom>
                    {feature.title}
                  </Typography>
                  <Typography variant="body1" color="text.secondary">
                    {feature.description}
                  </Typography>
                </CardContent>
                <CardActions sx={{ justifyContent: 'center', pb: 2 }}>
                  <Button
                    variant="contained"
                    onClick={feature.onClick}
                    fullWidth
                  >
                    {feature.action}
                  </Button>
                </CardActions>
              </Card>
            </Grid>
          );
        })}
      </Grid>
    </Container>
  );
};

export default HomePage;
