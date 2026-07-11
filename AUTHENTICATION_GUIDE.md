# E-Commerce Authentication & Authorization Implementation

## Overview
Complete JWT + Spring Security + Role-Based Access Control system for the E-Commerce platform.

## Architecture

### Backend (Spring Boot)
- **Authentication**: JWT (JSON Web Tokens) with HS512 algorithm
- **Framework**: Spring Security with stateless session management
- **Database**: H2 In-Memory with JPA/Hibernate ORM
- **Encryption**: BCrypt password encoding

### Frontend (React)
- **State Management**: AuthContext with useAuth hook
- **Routing**: Protected routes with ProtectedRoute component
- **HTTP Interception**: Automatic JWT attachment to requests
- **Persistence**: LocalStorage for token and user data

## Core Components

### Backend

#### Authentication Models
- **User**: Entity with username, email, password (bcrypt), roles association
- **Role**: Entity with name and permissions (ROLE_ADMIN, ROLE_USER)
- **Permission**: Fine-grained permissions (READ_PRODUCTS, WRITE_PRODUCTS, etc.)

#### Security Services
- **JwtTokenProvider**: Generates and validates JWT tokens
  - Token Lifetime: 24 hours (configurable)
  - Algorithm: HS512
  - Claims: username, authorities, issued-at, expiration

- **JwtAuthenticationFilter**: Intercepts requests to validate Bearer tokens
  - Extracts token from "Authorization: Bearer {token}" header
  - Validates token signature and expiration
  - Sets SecurityContext with user authorities

- **CustomUserDetailsService**: Loads user credentials from database
  - Converts User roles to GrantedAuthority objects
  - Throws UsernameNotFoundException for missing users

- **SecurityConfig**: Spring Security configuration
  - Enables global method security with @EnableMethodSecurity
  - CORS enabled for localhost:5173 (React dev server) and localhost:3000
  - CSRF disabled (stateless API)
  - Authorization rules per endpoint

#### API Endpoints
- **POST /api/auth/login**: Login with username/password, returns JWT token
- **POST /api/auth/register**: Register new user, assigned ROLE_USER by default
- **GET /api/auth/me**: Get current authenticated user info
- **POST /api/products**: Create product (ADMIN only)
- **PUT /api/products/{id}**: Update product (ADMIN only)
- **DELETE /api/products/{id}**: Delete product (ADMIN only)
- **GET /api/products**: List all products (public)
- **GET /api/products/{id}**: Get product details (public)

### Frontend

#### Components
- **LoginPage.jsx**: Login form with demo credentials
- **RegisterPage.jsx**: User registration form
- **Navbar.jsx**: Updated with user profile, logout button, admin-only controls
- **ProtectedRoute.jsx**: Route wrapper requiring authentication and optional role

#### Context/Hooks
- **AuthContext.jsx**: Global authentication state provider
  - Methods: login(), register(), logout()
  - Getters: isAuthenticated(), hasRole()
  - State: user, token, loading

#### Utilities
- **auth.js**: Token management utilities
  - setAuthToken(): Sets Authorization header in axios
  - getAuthToken(): Retrieves token from localStorage
  - isAuthenticated(): Checks if user is logged in

## Database Schema

```
app_user
├── id (PK)
├── username (UNIQUE)
├── email (UNIQUE)
├── password (bcrypt)
├── first_name
├── last_name
├── enabled (boolean)
└── roles (M-to-M → role)

role
├── id (PK)
├── name (UNIQUE): ROLE_ADMIN, ROLE_USER
├── description
└── permissions (M-to-M → permission)

permission
├── id (PK)
├── name (UNIQUE): READ_PRODUCTS, WRITE_PRODUCTS, DELETE_PRODUCTS, MANAGE_USERS, VIEW_ORDERS, MANAGE_ORDERS
└── description

Join Tables:
- app_user_role (user_id, role_id)
- role_permission (role_id, permission_id)
```

## Default Users

Auto-created on application startup:

### Admin User
- Username: `admin`
- Password: `admin123`
- Email: `admin@ecommerce.com`
- Role: ROLE_ADMIN
- Permissions: All

### Regular User
- Username: `user`
- Password: `user123`
- Email: `user@ecommerce.com`
- Role: ROLE_USER
- Permissions: READ_PRODUCTS, VIEW_ORDERS

## Authentication Flow

### Login Flow
1. User enters credentials on LoginPage
2. Frontend sends POST /api/auth/login with username/password
3. Backend validates credentials against database
4. Backend generates JWT token with user roles
5. Frontend receives token and user info
6. Frontend stores token in localStorage and AuthContext
7. Frontend adds token to all subsequent requests (Authorization: Bearer {token})
8. User redirected to dashboard

### Request Flow
1. React component calls API endpoint
2. Axios interceptor automatically adds JWT from localStorage
3. Backend receives request with Authorization header
4. JwtAuthenticationFilter extracts and validates token
5. SecurityContext populated with user authorities
6. @PreAuthorize checks user roles
7. If authorized: endpoint executes, returns 200
8. If unauthorized: endpoint returns 403 Forbidden

### Logout Flow
1. User clicks logout button
2. Frontend clears localStorage token
3. Frontend clears AuthContext state
4. Frontend redirects to login page

## Testing

### Run Full E2E Test Suite
```bash
./test-auth-e2e.sh
```

### Test Individual Endpoints

**Login as Admin:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Create Product (Admin):**
```bash
TOKEN="your_jwt_token_here"
curl -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer $TOKEN" \
  -F "name=New Product" \
  -F "description=Product description" \
  -F "price=99.99" \
  -F "inventory=10"
```

**Get Protected Profile:**
```bash
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer $TOKEN"
```

## Role-Based Authorization

### ROLE_ADMIN
- Can create, update, delete products
- Can manage users
- Can view all orders
- Can manage orders

### ROLE_USER
- Can read products
- Can view own orders
- Cannot create/update/delete products
- Cannot manage users

## JWT Token Structure

```
Header: { alg: "HS512" }
Payload: {
  sub: "admin",
  authorities: "ROLE_ADMIN,WRITE_PRODUCTS,DELETE_PRODUCTS,MANAGE_USERS,VIEW_ORDERS,MANAGE_ORDERS",
  iat: 1783657980,
  exp: 1783744380
}
Signature: HMAC-SHA512(base64(header) + "." + base64(payload), secret)
```

## Configuration

### Backend (application.properties)
```properties
jwt.secret=YourSuperSecretKeyThatIsAtLeast256BitsLongForHS512AlgorithmSecurityCryptoKeyX256...
jwt.expiration=86400000
server.port=8080
spring.datasource.url=jdbc:h2:mem:testdb
```

### Frontend (.env)
```
VITE_API_URL=http://localhost:8080
```

## Security Features

✅ **Password Security**
- BCrypt hashing with 10-round salt
- Original password never stored in database

✅ **Token Security**
- JWT signed with HS512 algorithm
- Token expiration after 24 hours
- Stateless session management
- No cookie dependency

✅ **Authorization**
- Method-level security with @PreAuthorize
- Role-based access control (RBAC)
- Fine-grained permissions per role

✅ **CORS**
- Only localhost:5173 and localhost:3000 allowed
- Credentials allowed in CORS requests

✅ **CSRF Protection**
- Disabled for stateless REST API
- Not needed with token-based auth

## Troubleshooting

### Issue: 401 Unauthorized on Protected Endpoints
- **Cause**: Missing or invalid JWT token
- **Solution**: Ensure token is in Authorization header as "Bearer {token}"

### Issue: 403 Forbidden Despite Valid Token
- **Cause**: User lacks required role for endpoint
- **Solution**: Verify user has ROLE_ADMIN for admin endpoints

### Issue: Token Not Being Sent in Requests
- **Cause**: AuthContext not properly initialized or token not in localStorage
- **Solution**: Ensure app is wrapped in AuthProvider; check browser localStorage

### Issue: CORS Errors
- **Cause**: Frontend running on different port than configured
- **Solution**: Update CORS configuration in SecurityConfig to include frontend port

## Next Steps

1. **Production Deployment**
   - Use PostgreSQL instead of H2
   - Set strong JWT secret in environment variables
   - Enable HTTPS/SSL
   - Set secure CORS policy
   - Implement token refresh mechanism

2. **Enhanced Features**
   - Implement refresh tokens for longer sessions
   - Add two-factor authentication (2FA)
   - Email verification on registration
   - Password reset functionality
   - Account lockout after failed attempts

3. **Monitoring**
   - Log all authentication attempts
   - Alert on suspicious activities
   - Track user sessions
   - Monitor failed login attempts

## File Structure

```
Backend:
ecom-project-be/src/main/java/com/interviewprep/ecom_project_be/
├── models/
│   ├── User.java
│   ├── Role.java
│   ├── Permission.java
│   ├── LoginRequest.java
│   ├── LoginResponse.java
│   ├── RegisterRequest.java
│   └── UserResponse.java
├── repositories/
│   ├── UserRepository.java
│   ├── RoleRepository.java
│   └── PermissionRepository.java
├── services/
│   └── UserService.java
├── security/
│   ├── JwtTokenProvider.java
│   ├── JwtAuthenticationFilter.java
│   └── CustomUserDetailsService.java
├── config/
│   ├── SecurityConfig.java
│   └── RoleAndPermissionInitializer.java
└── controllers/
    └── AuthController.java

Frontend:
ecom-project-ux/src/
├── context/
│   ├── AuthContext.jsx
│   └── ProtectedRoute.jsx
├── pages/
│   ├── LoginPage.jsx
│   ├── RegisterPage.jsx
├── components/
│   └── Navbar.jsx
└── utils/
    └── auth.js
```

## Testing Results

✅ Admin login with valid credentials  
✅ Regular user login with valid credentials  
✅ Invalid credentials correctly rejected  
✅ Products listing accessible without authentication  
✅ JWT token validation for protected endpoints  
✅ Role-based authorization enforcement  
✅ User profile retrieval with authentication  
✅ Token persistence across multiple requests  
✅ Protected endpoints require authentication  

## Conclusion

This authentication system provides:
- Secure JWT-based authentication
- Granular role-based access control
- Full frontend integration with protected routes
- Production-ready Spring Security configuration
- Comprehensive testing suite

The system is ready for production deployment with appropriate database migration and environment configuration.
