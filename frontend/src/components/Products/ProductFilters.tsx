import React, { useState, useEffect } from 'react';
import {
  Paper,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Button,
  Box,
  Grid,
  Typography,
} from '@mui/material';
import { Search, Clear } from '@mui/icons-material';
import { useAppSelector, useAppDispatch } from '../../hooks';
import { setFilters, clearFilters, fetchCategories } from '../../store/slices/productSlice';
import { ProductFilters } from '../../types';

const ProductFiltersComponent: React.FC = () => {
  const dispatch = useAppDispatch();
  const { categories, filters } = useAppSelector((state) => state.products);

  const [localFilters, setLocalFilters] = useState<ProductFilters>({
    name: '',
    category: '',
    minPrice: undefined,
    maxPrice: undefined,
  });

  const [isUserTyping, setIsUserTyping] = useState(false);

  useEffect(() => {
    dispatch(fetchCategories());
  }, [dispatch]);

  useEffect(() => {
    // Only sync from Redux to local state if user is not actively typing
    if (!isUserTyping) {
      setLocalFilters({
        name: filters.name || '',
        category: filters.category || 'ALL_CATEGORIES',
        minPrice: filters.minPrice,
        maxPrice: filters.maxPrice,
      });
    }
  }, [filters, isUserTyping]);

  // Note: isUserTyping is only reset manually in handleApplyFilters and handleClearFilters

  const handleFilterChange = (field: keyof ProductFilters, value: any) => {
    setIsUserTyping(true);
    setLocalFilters(prev => ({
      ...prev,
      [field]: value,
    }));
  };

  // Handle immediate apply for category changes
  const handleCategoryChange = (value: string) => {
    setIsUserTyping(true);
    setLocalFilters(prev => ({
      ...prev,
      category: value,
    }));
    
    // Apply filters immediately for category changes
    const cleanFilters: ProductFilters = {
      page: 0,
      size: 10,
    };

    // Only add category filter if it's not "All Categories"
    if (value && value !== 'ALL_CATEGORIES' && value.trim() !== '') {
      cleanFilters.category = value;
    }

    dispatch(setFilters(cleanFilters));
    setIsUserTyping(false);
  };

  const handleApplyFilters = () => {
    setIsUserTyping(false);
    const cleanFilters: ProductFilters = {
      page: 0,
      size: 10,
    };

    // Only add filters that have meaningful values
    if (localFilters.name && localFilters.name.trim() !== '') {
      cleanFilters.name = localFilters.name;
    }
    if (localFilters.category && localFilters.category !== 'ALL_CATEGORIES' && localFilters.category.trim() !== '') {
      cleanFilters.category = localFilters.category;
    }
    if (localFilters.minPrice !== undefined && localFilters.minPrice !== null) {
      cleanFilters.minPrice = localFilters.minPrice;
    }
    if (localFilters.maxPrice !== undefined && localFilters.maxPrice !== null) {
      cleanFilters.maxPrice = localFilters.maxPrice;
    }

    dispatch(setFilters(cleanFilters));
  };

  const handleClearFilters = () => {
    setIsUserTyping(false);
    setLocalFilters({
      name: '',
      category: 'ALL_CATEGORIES',
      minPrice: undefined,
      maxPrice: undefined,
    });
    dispatch(clearFilters());
  };

  return (
    <Paper sx={{ p: 3, mb: 3 }}>
      <Typography variant="h6" gutterBottom>
        Filter Products
      </Typography>
      
      <Grid container spacing={2} alignItems="center">
        <Grid item xs={12} sm={6} md={3}>
          <TextField
            fullWidth
            label="Search by name"
            value={localFilters.name}
            onChange={(e) => handleFilterChange('name', e.target.value)}
            InputProps={{
              startAdornment: <Search sx={{ mr: 1, color: 'text.secondary' }} />,
            }}
          />
        </Grid>
        
        <Grid item xs={12} sm={6} md={3}>
          <FormControl fullWidth>
            <InputLabel>Category</InputLabel>
            <Select
              value={localFilters.category || 'ALL_CATEGORIES'}
              label="Category"
              onChange={(e) => handleCategoryChange(e.target.value)}
            >
              <MenuItem value="ALL_CATEGORIES">
                All Categories
              </MenuItem>
              {categories.map((category) => (
                <MenuItem key={category} value={category}>
                  {category}
                </MenuItem>
              ))}
            </Select>
          </FormControl>
        </Grid>
        
        <Grid item xs={12} sm={6} md={2}>
          <TextField
            fullWidth
            label="Min Price"
            type="number"
            value={localFilters.minPrice || ''}
            onChange={(e) => handleFilterChange('minPrice', e.target.value ? parseFloat(e.target.value) : undefined)}
            inputProps={{ min: 0, step: 0.01 }}
          />
        </Grid>
        
        <Grid item xs={12} sm={6} md={2}>
          <TextField
            fullWidth
            label="Max Price"
            type="number"
            value={localFilters.maxPrice || ''}
            onChange={(e) => handleFilterChange('maxPrice', e.target.value ? parseFloat(e.target.value) : undefined)}
            inputProps={{ min: 0, step: 0.01 }}
          />
        </Grid>
        
        <Grid item xs={12} sm={12} md={2}>
          <Box sx={{ display: 'flex', gap: 1 }}>
            <Button
              variant="contained"
              onClick={handleApplyFilters}
              startIcon={<Search />}
              fullWidth
            >
              Apply
            </Button>
            <Button
              variant="outlined"
              onClick={handleClearFilters}
              startIcon={<Clear />}
              fullWidth
            >
              Clear
            </Button>
          </Box>
        </Grid>
      </Grid>
    </Paper>
  );
};

export default ProductFiltersComponent;
