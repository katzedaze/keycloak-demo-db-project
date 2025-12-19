#!/bin/bash

echo "=== Testing RBAC API ==="

# Get token for basic_user
echo "Getting token for basic_user..."
BASIC_TOKEN=$(curl -s -X POST "http://localhost:8080/realms/news_realm/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=news_app_client" \
  -d "grant_type=password" \
  -d "username=basic_user" \
  -d "password=password123" | jq -r '.access_token')

echo "Token obtained: ${BASIC_TOKEN:0:50}..."

# Test basic articles with basic_user
echo -e "\n=== Testing GET /api/articles/basic with basic_user (should succeed) ==="
curl -s -H "Authorization: Bearer $BASIC_TOKEN" "http://localhost:8081/api/articles/basic" | jq '.[0:2] | .[] | {id, title, type}'

# Test premium articles with basic_user
echo -e "\n=== Testing GET /api/articles/premium with basic_user (should fail with 403) ==="
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -H "Authorization: Bearer $BASIC_TOKEN" "http://localhost:8081/api/articles/premium")
echo "HTTP Status: $HTTP_CODE"

# Get token for premium_user
echo -e "\n=== Getting token for premium_user... ==="
PREMIUM_TOKEN=$(curl -s -X POST "http://localhost:8080/realms/news_realm/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=news_app_client" \
  -d "grant_type=password" \
  -d "username=premium_user" \
  -d "password=password123" | jq -r '.access_token')

echo "Token obtained: ${PREMIUM_TOKEN:0:50}..."

# Test basic articles with premium_user
echo -e "\n=== Testing GET /api/articles/basic with premium_user (should succeed) ==="
curl -s -H "Authorization: Bearer $PREMIUM_TOKEN" "http://localhost:8081/api/articles/basic" | jq '.[0:2] | .[] | {id, title, type}'

# Test premium articles with premium_user
echo -e "\n=== Testing GET /api/articles/premium with premium_user (should succeed) ==="
curl -s -H "Authorization: Bearer $PREMIUM_TOKEN" "http://localhost:8081/api/articles/premium" | jq '.[0:2] | .[] | {id, title, type}'

# Test specific article
echo -e "\n=== Testing GET /api/articles/1 with basic_user (should succeed for BASIC article) ==="
curl -s -H "Authorization: Bearer $BASIC_TOKEN" "http://localhost:8081/api/articles/1" | jq '{id, title, type}'

echo -e "\n=== Testing GET /api/articles/6 with basic_user (should fail with 403 for PREMIUM article) ==="
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -H "Authorization: Bearer $BASIC_TOKEN" "http://localhost:8081/api/articles/6")
echo "HTTP Status: $HTTP_CODE"

echo -e "\n=== Testing GET /api/articles/6 with premium_user (should succeed for PREMIUM article) ==="
curl -s -H "Authorization: Bearer $PREMIUM_TOKEN" "http://localhost:8081/api/articles/6" | jq '{id, title, type}'

# Get token for admin_user
echo -e "\n=== Getting token for admin_user... ==="
ADMIN_TOKEN=$(curl -s -X POST "http://localhost:8080/realms/news_realm/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=news_app_client" \
  -d "grant_type=password" \
  -d "username=admin_user" \
  -d "password=password123" | jq -r '.access_token')

echo "Token obtained: ${ADMIN_TOKEN:0:50}..."

# Test admin can read all articles
echo -e "\n=== Testing GET /api/articles/basic with admin_user (should succeed) ==="
curl -s -H "Authorization: Bearer $ADMIN_TOKEN" "http://localhost:8081/api/articles/basic" | jq '.[0:1] | .[] | {id, title, type}'

echo -e "\n=== Testing GET /api/articles/premium with admin_user (should succeed) ==="
curl -s -H "Authorization: Bearer $ADMIN_TOKEN" "http://localhost:8081/api/articles/premium" | jq '.[0:1] | .[] | {id, title, type}'

# Test basic_user cannot create article
echo -e "\n=== Testing POST /api/articles with basic_user (should fail with 403) ==="
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST "http://localhost:8081/api/articles" \
  -H "Authorization: Bearer $BASIC_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"New Article","content":"Test content","type":"BASIC","author":"Test"}')
echo "HTTP Status: $HTTP_CODE"

# Test premium_user cannot create article
echo -e "\n=== Testing POST /api/articles with premium_user (should fail with 403) ==="
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST "http://localhost:8081/api/articles" \
  -H "Authorization: Bearer $PREMIUM_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"New Article","content":"Test content","type":"BASIC","author":"Test"}')
echo "HTTP Status: $HTTP_CODE"

# Test admin can create article
echo -e "\n=== Testing POST /api/articles with admin_user (should succeed) ==="
NEW_ARTICLE=$(curl -s -X POST "http://localhost:8081/api/articles" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Admin Created Article","content":"This article was created by admin","type":"BASIC","author":"Admin User"}')
echo "$NEW_ARTICLE" | jq '{id, title, type, author}'
NEW_ARTICLE_ID=$(echo "$NEW_ARTICLE" | jq -r '.id')

# Test admin can update article
echo -e "\n=== Testing PUT /api/articles/${NEW_ARTICLE_ID} with admin_user (should succeed) ==="
curl -s -X PUT "http://localhost:8081/api/articles/${NEW_ARTICLE_ID}" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Updated Article Title","content":"This article was updated by admin"}' | jq '{id, title, type}'

# Test basic_user cannot update article
echo -e "\n=== Testing PUT /api/articles/${NEW_ARTICLE_ID} with basic_user (should fail with 403) ==="
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X PUT "http://localhost:8081/api/articles/${NEW_ARTICLE_ID}" \
  -H "Authorization: Bearer $BASIC_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Hacked Title"}')
echo "HTTP Status: $HTTP_CODE"

# Test basic_user cannot delete article
echo -e "\n=== Testing DELETE /api/articles/${NEW_ARTICLE_ID} with basic_user (should fail with 403) ==="
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "http://localhost:8081/api/articles/${NEW_ARTICLE_ID}" \
  -H "Authorization: Bearer $BASIC_TOKEN")
echo "HTTP Status: $HTTP_CODE"

# Test admin can delete article
echo -e "\n=== Testing DELETE /api/articles/${NEW_ARTICLE_ID} with admin_user (should succeed) ==="
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "http://localhost:8081/api/articles/${NEW_ARTICLE_ID}" \
  -H "Authorization: Bearer $ADMIN_TOKEN")
echo "HTTP Status: $HTTP_CODE"

echo -e "\n=== All tests completed ==="
