# E-commerce Frontend

A modern React frontend application for the e-commerce platform, built with TypeScript, Material-UI, and Redux Toolkit.

## Features

### Core Functionality
- **User Authentication**: Login and registration with form validation
- **Product Management**: Browse products with advanced filtering and search
- **Shopping Cart**: Add/remove products with quantity management
- **Order Management**: View order history and track order status
- **Responsive Design**: Mobile-first approach with Material-UI components

### Technical Features
- **State Management**: Redux Toolkit with TypeScript
- **Routing**: React Router with protected routes
- **Form Validation**: Custom validation utilities
- **API Integration**: Axios with error handling and interceptors
- **Persistence**: Local storage for cart and authentication state
- **Loading States**: Proper loading and error handling throughout

## Technology Stack

- **Frontend**: React 18, TypeScript
- **UI Library**: Material-UI (MUI) v5
- **State Management**: Redux Toolkit
- **Routing**: React Router v6
- **HTTP Client**: Axios
- **Build Tool**: Create React App
- **Styling**: Material-UI theme system

## Project Structure

```
src/
├── components/          # Reusable UI components
│   ├── Auth/           # Authentication components
│   ├── Cart/           # Shopping cart components
│   ├── Layout/         # Layout components (Header, Layout)
│   ├── Orders/         # Order management components
│   └── Products/       # Product display components
├── hooks/              # Custom React hooks
├── pages/              # Page components
├── store/              # Redux store and slices
│   └── slices/         # Redux slices for different features
├── types/              # TypeScript type definitions
├── utils/              # Utility functions
│   ├── api.ts          # API client and error handling
│   ├── validation.ts   # Form validation utilities
│   └── cartPersistence.ts # Cart persistence logic
└── App.tsx             # Main application component
```

## Quick Start with Docker (Recommended)

### Prerequisites
- Docker and Docker Compose installed
- Git (to clone the repository)

### Running with Docker

1. **Clone the repository and navigate to the root directory:**
   ```bash
   cd e-commerce-application
   ```

2. **Start all services (Frontend, Backend, Database):**
   ```bash
   docker-compose up --build
   ```

3. **Access the application:**
   - **Frontend**: http://localhost:3000
   - **Backend API**: http://localhost:8080
   - **API Documentation**: http://localhost:8080/swagger-ui.html

The Docker setup automatically:
- Builds and serves the React frontend with Nginx
- Starts the Spring Boot backend API
- Sets up PostgreSQL database with migrations
- Configures networking between all services

## Manual Setup (Alternative)

### Prerequisites
- Node.js 16+ and npm
- Backend API running on `http://localhost:8080`

### Installation

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm start
```

4. Open [http://localhost:3000](http://localhost:3000) to view it in the browser.

### Available Scripts

- `npm start` - Runs the app in development mode
- `npm run build` - Builds the app for production
- `npm test` - Launches the test runner
- `npm run test:quiet` - Run tests without verbose output
- `npm run test:single` - Run tests once without watch mode
- `npm eject` - Ejects from Create React App (one-way operation)

## Features Overview

### Authentication
- **Login Page**: Username/password authentication
- **Registration Page**: User registration with validation
- **Protected Routes**: Automatic redirect to login for protected pages
- **JWT Token Management**: Automatic token handling and refresh

### Product Management
- **Product List**: Paginated product listing with filters
- **Product Search**: Search by name, category, and price range
- **Product Detail**: Detailed product view with add to cart functionality
- **Category Filtering**: Filter products by category
- **Price Range Filtering**: Filter products by price range

### Shopping Cart
- **Add to Cart**: Add products with quantity selection
- **Cart Management**: Update quantities and remove items
- **Cart Persistence**: Cart state saved to localStorage
- **Cart Summary**: Order total and checkout functionality

### Order Management
- **Order Creation**: Create orders from cart items
- **Order History**: View past orders with pagination
- **Order Details**: Detailed order view with status tracking
- **Order Cancellation**: Cancel pending orders

## State Management

The application uses Redux Toolkit for state management with the following slices:

- **authSlice**: User authentication and profile data
- **productSlice**: Product data and filtering
- **cartSlice**: Shopping cart state
- **orderSlice**: Order management and history

## API Integration

The frontend communicates with the backend API through:

- **API Client**: Axios-based client with interceptors
- **Error Handling**: Centralized error handling and user feedback
- **Loading States**: Proper loading indicators for async operations
- **Token Management**: Automatic JWT token handling

## Form Validation

Custom validation system with:

- **Field Validation**: Individual field validation rules
- **Form Validation**: Complete form validation
- **Real-time Validation**: Validation on input change
- **Error Display**: User-friendly error messages

## Responsive Design

The application is fully responsive with:

- **Mobile-first Design**: Optimized for mobile devices
- **Material-UI Components**: Consistent design system
- **Flexible Layout**: Adapts to different screen sizes
- **Touch-friendly**: Optimized for touch interactions

## Error Handling

Comprehensive error handling includes:

- **API Errors**: Network and server error handling
- **Validation Errors**: Form validation error display
- **Loading States**: Loading indicators for async operations
- **User Feedback**: Toast notifications and alert messages

## Performance Optimizations

- **Code Splitting**: Route-based code splitting
- **Lazy Loading**: Lazy loading of components
- **Memoization**: React.memo and useMemo for performance
- **Bundle Optimization**: Optimized bundle size

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## Docker Commands

### Development with Docker
```bash
# Start all services
docker-compose up --build

# Start in background
docker-compose up -d

# View logs
docker-compose logs -f frontend

# Stop all services
docker-compose down

# Rebuild frontend only
docker-compose build frontend

# Execute commands in container
docker-compose exec frontend sh
```

### Docker Health Checks
- **Frontend**: http://localhost:3000/health
- **Backend API**: http://localhost:8080/actuator/health

## API Integration

The frontend communicates with the backend API through:
- **API Client**: Axios-based client with interceptors
- **Proxy Configuration**: Development proxy to `http://localhost:8080`
- **Production**: Nginx proxy configuration in Docker setup
- **Error Handling**: Centralized error handling and user feedback
- **Loading States**: Proper loading indicators for async operations
- **Token Management**: Automatic JWT token handling

## License

This project is licensed under the MIT License.

## Additional Resources

- **Docker Setup Guide**: See `DOCKER.md` in the project root for detailed Docker instructions
- **Backend Documentation**: See `backend/README.md` for API documentation and Swagger access
- **API Documentation**: Access Swagger UI at http://localhost:8080/swagger-ui.html when running with Docker
