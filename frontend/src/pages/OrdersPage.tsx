import React from 'react';
import Layout from '../components/Layout/Layout';
import OrderList from '../components/Orders/OrderList';

const OrdersPage: React.FC = () => {
  return (
    <Layout>
      <OrderList />
    </Layout>
  );
};

export default OrdersPage;
