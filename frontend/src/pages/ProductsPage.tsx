import React from 'react';
import Layout from '../components/Layout/Layout';
import ProductFiltersComponent from '../components/Products/ProductFilters';
import ProductList from '../components/Products/ProductList';

const ProductsPage: React.FC = () => {
  return (
    <Layout>
      <ProductFiltersComponent />
      <ProductList />
    </Layout>
  );
};

export default ProductsPage;
