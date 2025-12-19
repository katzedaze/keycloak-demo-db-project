#!/bin/bash

# Get admin token
ADMIN_TOKEN=$(curl -s -X POST "http://localhost:8080/realms/master/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "username=admin" \
  -d "password=admin" \
  -d "grant_type=password" \
  -d "client_id=admin-cli" | jq -r '.access_token')

echo "Admin token obtained"

# Assign admin_access role to admin_user
curl -s -X POST "http://localhost:8080/admin/realms/news_realm/users/1b41b8c6-e6ff-4881-ac3b-bcb6310cc6c5/role-mappings/clients/20726bbd-c350-48a3-aea0-9a345c5e4f44" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '[{"id":"3d027393-bbed-4e80-bc30-549545d1c9c1","name":"admin_access"}]'

echo ""
echo "admin_access role assigned to admin_user"
