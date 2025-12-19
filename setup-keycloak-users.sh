#!/bin/bash

# Keycloak User Setup Script
# This script creates users and assigns roles in Keycloak

KEYCLOAK_URL="http://localhost:8080"
ADMIN_USER="admin"
ADMIN_PASSWORD="admin"
REALM="news_realm"
CLIENT_ID="news_app_client"

echo "Waiting for Keycloak to be ready..."
until curl -s "${KEYCLOAK_URL}/health/ready" > /dev/null 2>&1; do
    echo "Keycloak is not ready yet. Waiting..."
    sleep 5
done

echo "Keycloak is ready!"

# Get admin access token
echo "Getting admin access token..."
ADMIN_TOKEN=$(curl -s -X POST "${KEYCLOAK_URL}/realms/master/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "username=${ADMIN_USER}" \
  -d "password=${ADMIN_PASSWORD}" \
  -d "grant_type=password" \
  -d "client_id=admin-cli" | jq -r '.access_token')

if [ -z "$ADMIN_TOKEN" ] || [ "$ADMIN_TOKEN" = "null" ]; then
    echo "Failed to get admin access token"
    exit 1
fi

echo "Admin token obtained successfully"

# Function to create user
create_user() {
    local username=$1
    local email=$2
    local password=$3
    local role=$4

    echo "Creating user: ${username}"

    # Create user
    USER_ID=$(curl -s -X POST "${KEYCLOAK_URL}/admin/realms/${REALM}/users" \
      -H "Authorization: Bearer ${ADMIN_TOKEN}" \
      -H "Content-Type: application/json" \
      -d "{
        \"username\": \"${username}\",
        \"email\": \"${email}\",
        \"enabled\": true,
        \"emailVerified\": true,
        \"credentials\": [{
          \"type\": \"password\",
          \"value\": \"${password}\",
          \"temporary\": false
        }]
      }" -v 2>&1 | grep -i "location:" | sed 's/.*\///')

    if [ -z "$USER_ID" ]; then
        echo "Failed to create user ${username}"
        return 1
    fi

    echo "User ${username} created with ID: ${USER_ID}"

    # Get client UUID
    CLIENT_UUID=$(curl -s -X GET "${KEYCLOAK_URL}/admin/realms/${REALM}/clients?clientId=${CLIENT_ID}" \
      -H "Authorization: Bearer ${ADMIN_TOKEN}" | jq -r '.[0].id')

    if [ -z "$CLIENT_UUID" ] || [ "$CLIENT_UUID" = "null" ]; then
        echo "Failed to get client UUID"
        return 1
    fi

    # Get role ID
    ROLE_ID=$(curl -s -X GET "${KEYCLOAK_URL}/admin/realms/${REALM}/clients/${CLIENT_UUID}/roles/${role}" \
      -H "Authorization: Bearer ${ADMIN_TOKEN}" | jq -r '.id')

    if [ -z "$ROLE_ID" ] || [ "$ROLE_ID" = "null" ]; then
        echo "Failed to get role ID for ${role}"
        return 1
    fi

    # Assign role to user
    curl -s -X POST "${KEYCLOAK_URL}/admin/realms/${REALM}/users/${USER_ID}/role-mappings/clients/${CLIENT_UUID}" \
      -H "Authorization: Bearer ${ADMIN_TOKEN}" \
      -H "Content-Type: application/json" \
      -d "[{
        \"id\": \"${ROLE_ID}\",
        \"name\": \"${role}\"
      }]"

    echo "Role ${role} assigned to user ${username}"
}

# Create users
create_user "basic_user" "basic_user@example.com" "password123" "basic_access"
create_user "premium_user" "premium_user@example.com" "password123" "premium_access"
create_user "admin_user" "admin_user@example.com" "password123" "admin_access"

echo "User setup completed successfully!"
