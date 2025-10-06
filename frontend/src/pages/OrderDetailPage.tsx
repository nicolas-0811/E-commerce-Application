import React from 'react';
import Layout from '../components/Layout/Layout';
import OrderDetail from '../components/Orders/OrderDetail';

const OrderDetailPage: React.FC = () => {
  return (
    <Layout>
      <OrderDetail />
    </Layout>
  );
};

export default OrderDetailPage;
