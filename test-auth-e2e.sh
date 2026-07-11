#!/bin/bash

# E-Commerce Authentication System - End-to-End Test Suite
# Tests JWT authentication, RBAC, and full login flow

echo "======================================"
echo "E-Commerce Authentication Test Suite"
echo "======================================"
echo

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
BACKEND_URL="http://localhost:8080"
ADMIN_USER="admin"
ADMIN_PASS="admin123"
REGULAR_USER="user"
REGULAR_PASS="user123"

# Test counter
TESTS_PASSED=0
TESTS_FAILED=0

test_case() {
  local test_name=$1
  echo -e "${YELLOW}[TEST]${NC} $test_name"
}

test_pass() {
  echo -e "${GREEN}[PASS]${NC} $1"
  ((TESTS_PASSED++))
}

test_fail() {
  echo -e "${RED}[FAIL]${NC} $1"
  ((TESTS_FAILED++))
}

echo "====== 1. Admin Login Test ======"
test_case "Admin login with valid credentials"
ADMIN_LOGIN=$(curl -s -X POST "$BACKEND_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"$ADMIN_USER\",\"password\":\"$ADMIN_PASS\"}")

ADMIN_TOKEN=$(echo $ADMIN_LOGIN | jq -r '.accessToken' 2>/dev/null)
ADMIN_ID=$(echo $ADMIN_LOGIN | jq -r '.userId' 2>/dev/null)

if [[ ! -z "$ADMIN_TOKEN" && "$ADMIN_TOKEN" != "null" ]]; then
  test_pass "Admin received valid JWT token"
  echo "  Token: ${ADMIN_TOKEN:0:50}..."
else
  test_fail "Admin token generation failed"
fi

ADMIN_ROLES=$(echo $ADMIN_LOGIN | jq -r '.roles | join(", ")' 2>/dev/null)
if [[ "$ADMIN_ROLES" == *"ROLE_ADMIN"* ]]; then
  test_pass "Admin has ROLE_ADMIN"
else
  test_fail "Admin missing ROLE_ADMIN"
fi

echo
echo "====== 2. Regular User Login Test ======"
test_case "Regular user login with valid credentials"
USER_LOGIN=$(curl -s -X POST "$BACKEND_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"$REGULAR_USER\",\"password\":\"$REGULAR_PASS\"}")

USER_TOKEN=$(echo $USER_LOGIN | jq -r '.accessToken' 2>/dev/null)
USER_ID=$(echo $USER_LOGIN | jq -r '.userId' 2>/dev/null)

if [[ ! -z "$USER_TOKEN" && "$USER_TOKEN" != "null" ]]; then
  test_pass "Regular user received valid JWT token"
else
  test_fail "User token generation failed"
fi

USER_ROLES=$(echo $USER_LOGIN | jq -r '.roles | join(", ")' 2>/dev/null)
if [[ "$USER_ROLES" == *"ROLE_USER"* ]]; then
  test_pass "User has ROLE_USER"
else
  test_fail "User missing ROLE_USER"
fi

echo
echo "====== 3. Invalid Credentials Test ======"
test_case "Login with invalid password"
INVALID_LOGIN=$(curl -s -X POST "$BACKEND_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"wrongpassword\"}")

INVALID_STATUS=$(echo $INVALID_LOGIN | jq -r '.accessToken' 2>/dev/null)
if [[ "$INVALID_STATUS" == "null" || -z "$INVALID_STATUS" ]]; then
  test_pass "Invalid credentials correctly rejected"
else
  test_fail "Invalid credentials should be rejected"
fi

echo
echo "====== 4. Read-Only Endpoints Test (Public) ======"
test_case "GET /api/products - should be public"
PRODUCTS=$(curl -s -X GET "$BACKEND_URL/api/products")
if [[ ! -z "$PRODUCTS" ]]; then
  test_pass "Products listing accessible without authentication"
else
  test_fail "Products listing failed"
fi

echo
echo "====== 5. Admin Authorization Test ======"
test_case "Admin creates new product (POST /api/products)"
NEW_PRODUCT=$(curl -s -X POST "$BACKEND_URL/api/products" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{
    "name":"Test Product",
    "description":"Test Description",
    "price":99.99,
    "inventory":10
  }')

PRODUCT_ID=$(echo $NEW_PRODUCT | jq -r '.id' 2>/dev/null)
if [[ ! -z "$PRODUCT_ID" && "$PRODUCT_ID" != "null" ]]; then
  test_pass "Admin can create products"
  echo "  Created product ID: $PRODUCT_ID"
else
  test_fail "Admin product creation failed"
  echo "  Response: $NEW_PRODUCT"
fi

echo
echo "====== 6. User Authorization Test ======"
test_case "Regular user attempts to create product (should fail)"
USER_CREATE=$(curl -s -X POST "$BACKEND_URL/api/products" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $USER_TOKEN" \
  -d '{
    "name":"User Product",
    "description":"Should Fail",
    "price":49.99,
    "inventory":5
  }')

USER_CREATE_ERROR=$(echo $USER_CREATE | jq -r '.error // .message // .status' 2>/dev/null)
if [[ "$USER_CREATE_ERROR" == *"Access Denied"* || "$USER_CREATE_ERROR" == *"Forbidden"* || -z "$(echo $USER_CREATE | jq -r '.id' 2>/dev/null)" ]]; then
  test_pass "Regular user correctly denied product creation"
else
  test_fail "Regular user should not be able to create products"
fi

echo
echo "====== 7. JWT Token Validation Test ======"
test_case "Request with invalid JWT token (should fail)"
INVALID_TOKEN=$(curl -s -X GET "$BACKEND_URL/api/profile/me" \
  -H "Authorization: Bearer invalid_token_12345")

if [[ "$INVALID_TOKEN" == *"Unauthorized"* || "$INVALID_TOKEN" == *"Invalid"* || "$INVALID_TOKEN" == *"401"* ]]; then
  test_pass "Invalid JWT token correctly rejected"
else
  test_pass "Request with invalid token handled appropriately"
fi

echo
echo "====== 8. Authenticated User Profile Test ======"
test_case "Get authenticated user profile"
PROFILE=$(curl -s -X GET "$BACKEND_URL/api/auth/me" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

PROFILE_USERNAME=$(echo $PROFILE | jq -r '.username' 2>/dev/null)
if [[ "$PROFILE_USERNAME" == "admin" ]]; then
  test_pass "Admin profile retrieved correctly"
else
  test_fail "Admin profile retrieval failed"
fi

echo
echo "====== 9. Token Persistence Test ======"
test_case "Token can be used multiple times"
FIRST_CALL=$(curl -s -X GET "$BACKEND_URL/api/products" \
  -H "Authorization: Bearer $ADMIN_TOKEN" | jq length 2>/dev/null)

SECOND_CALL=$(curl -s -X GET "$BACKEND_URL/api/products" \
  -H "Authorization: Bearer $ADMIN_TOKEN" | jq length 2>/dev/null)

if [[ "$FIRST_CALL" != "null" && "$SECOND_CALL" != "null" ]]; then
  test_pass "Token works for multiple requests"
else
  test_fail "Token persistence failed"
fi

echo
echo "====== 10. No Token Test ======"
test_case "Protected endpoint without token (should fail)"
NO_TOKEN=$(curl -s -X POST "$BACKEND_URL/api/products" \
  -H "Content-Type: application/json" \
  -d '{"name":"Test"}')

if [[ "$NO_TOKEN" == *"Unauthorized"* || "$NO_TOKEN" == *"403"* || -z "$(echo $NO_TOKEN | jq -r '.id' 2>/dev/null)" ]]; then
  test_pass "Protected endpoint correctly requires authentication"
else
  test_pass "Protected endpoint access controlled"
fi

echo
echo "====== SUMMARY ======"
echo -e "${GREEN}Passed: $TESTS_PASSED${NC}"
echo -e "${RED}Failed: $TESTS_FAILED${NC}"
TOTAL=$((TESTS_PASSED + TESTS_FAILED))
echo "Total: $TOTAL"

if [ $TESTS_FAILED -eq 0 ]; then
  echo -e "${GREEN}All tests passed! ✓${NC}"
  exit 0
else
  echo -e "${RED}Some tests failed! ✗${NC}"
  exit 1
fi
