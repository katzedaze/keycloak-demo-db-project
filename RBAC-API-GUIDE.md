# RBAC記事管理API ガイド

## 概要

このプロジェクトは、Keycloakを使用したRBAC（Role-Based Access Control）を実装した記事管理APIです。

## ロール定義

| ロール | 説明 | アクセス権 |
|--------|------|-----------|
| `basic_access` | 通常ユーザー | 通常記事の閲覧のみ可能 |
| `premium_access` | プレミアムユーザー | 通常記事とプレミアム記事の閲覧のみ可能 |
| `admin_access` | 管理者 | 全記事の閲覧・作成・更新・削除が可能 |

## ユーザー

| ユーザー名 | メールアドレス | パスワード | ロール |
|-----------|--------------|----------|--------|
| basic_user | <basic_user@example.com> | password123 | basic_access |
| premium_user | <premium_user@example.com> | password123 | premium_access |
| admin_user | <admin_user@example.com> | password123 | admin_access |

## セットアップ手順

### 1. コンテナの起動

```bash
docker-compose up -d
```

### 2. Keycloakユーザーの作成

Keycloakが完全に起動したら（約1-2分）、以下のスクリプトを実行してユーザーを作成します：

```bash
./setup-keycloak-users.sh
```

または、手動でKeycloak管理コンソールから作成できます：

1. <http://localhost:8080> にアクセス
2. `admin` / `admin` でログイン
3. `news_realm` を選択
4. Users → Add user でユーザーを作成
5. Credentials タブでパスワードを設定
6. Role Mapping タブで `news_app_client` のロールを割り当て

### 3. サンプルデータの確認

アプリケーション起動時に、以下のサンプル記事が自動的に作成されます：

- **通常記事**: 5件
  - Introduction to Spring Boot
  - Getting Started with Docker
  - REST API Best Practices
  - Database Design Fundamentals
  - Version Control with Git

- **プレミアム記事**: 5件
  - Advanced Spring Security with OAuth2 and JWT
  - Microservices Architecture Patterns
  - Performance Optimization in Production
  - Kubernetes in Production: Advanced Topics
  - Building Event-Driven Systems with Kafka

## API エンドポイント

### 1. すべての通常記事を取得

**エンドポイント**: `GET /api/articles/basic`

**必要なロール**: `basic_access`、`premium_access`、または `admin_access`

**例**:

```bash
# アクセストークンを取得
TOKEN=$(curl -s -X POST http://localhost:8080/realms/news_realm/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=news_app_client" \
  -d "client_secret=YOUR_CLIENT_SECRET" \
  -d "grant_type=password" \
  -d "username=basic_user" \
  -d "password=password123" | jq -r '.access_token')

# APIを呼び出し
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8081/api/articles/basic | jq .
```

**レスポンス例**:

```json
[
  {
    "id": 1,
    "title": "Introduction to Spring Boot",
    "content": "Spring Boot makes it easy to create...",
    "type": "BASIC",
    "author": "John Doe",
    "createdAt": "2025-12-19T10:00:00",
    "updatedAt": "2025-12-19T10:00:00"
  }
]
```

### 2. すべてのプレミアム記事を取得

**エンドポイント**: `GET /api/articles/premium`

**必要なロール**: `premium_access` または `admin_access`

**例**:

```bash
# プレミアムユーザーのトークンを取得
TOKEN=$(curl -s -X POST http://localhost:8080/realms/news_realm/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=news_app_client" \
  -d "client_secret=YOUR_CLIENT_SECRET" \
  -d "grant_type=password" \
  -d "username=premium_user" \
  -d "password=password123" | jq -r '.access_token')

# APIを呼び出し
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8081/api/articles/premium | jq .
```

### 3. 記事IDで記事を取得

**エンドポイント**: `GET /api/articles/{id}`

**必要なロール**:

- 通常記事の場合: `basic_access` または `premium_access`
- プレミアム記事の場合: `premium_access`

**例**:

```bash
# 通常記事（ID: 1）を取得
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8081/api/articles/1 | jq .

# プレミアム記事（ID: 6）を取得
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8081/api/articles/6 | jq .
```

### 4. 記事を作成（管理者のみ）

**エンドポイント**: `POST /api/articles`

**必要なロール**: `admin_access`

**例**:

```bash
curl -X POST http://localhost:8081/api/articles \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "New Article",
    "content": "This is a new article content",
    "type": "BASIC",
    "author": "Admin User"
  }' | jq .
```

### 5. 記事を更新（管理者のみ）

**エンドポイント**: `PUT /api/articles/{id}`

**必要なロール**: `admin_access`

**例**:

```bash
curl -X PUT http://localhost:8081/api/articles/1 \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated Article Title",
    "content": "This is the updated content"
  }' | jq .
```

### 6. 記事を削除（管理者のみ）

**エンドポイント**: `DELETE /api/articles/{id}`

**必要なロール**: `admin_access`

**例**:

```bash
curl -X DELETE http://localhost:8081/api/articles/1 \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

## アクセス制御のテスト

### テストシナリオ 1: basic_userで通常記事にアクセス

```bash
# basic_userのトークン取得
BASIC_TOKEN=$(curl -s -X POST http://localhost:8080/realms/news_realm/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=news_app_client" \
  -d "client_secret=YOUR_CLIENT_SECRET" \
  -d "grant_type=password" \
  -d "username=basic_user" \
  -d "password=password123" | jq -r '.access_token')

# 通常記事を取得（成功するはず）
curl -H "Authorization: Bearer $BASIC_TOKEN" \
  http://localhost:8081/api/articles/basic

# プレミアム記事を取得（403 Forbiddenになるはず）
curl -H "Authorization: Bearer $BASIC_TOKEN" \
  http://localhost:8081/api/articles/premium
```

### テストシナリオ 2: premium_userで全記事にアクセス

```bash
# premium_userのトークン取得
PREMIUM_TOKEN=$(curl -s -X POST http://localhost:8080/realms/news_realm/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=news_app_client" \
  -d "client_secret=YOUR_CLIENT_SECRET" \
  -d "grant_type=password" \
  -d "username=premium_user" \
  -d "password=password123" | jq -r '.access_token')

# 通常記事を取得（成功するはず）
curl -H "Authorization: Bearer $PREMIUM_TOKEN" \
  http://localhost:8081/api/articles/basic

# プレミアム記事を取得（成功するはず）
curl -H "Authorization: Bearer $PREMIUM_TOKEN" \
  http://localhost:8081/api/articles/premium
```

### テストシナリオ 3: 認証なしでアクセス

```bash
# 認証なしでアクセス（401 Unauthorizedになるはず）
curl http://localhost:8081/api/articles/basic
```

## クライアントシークレットの取得

1. Keycloak管理コンソール（<http://localhost:8080）にログイン>
2. `news_realm` を選択
3. Clients → `news_app_client` を選択
4. Credentials タブを開く
5. `Client Secret` をコピー

## トラブルシューティング

### 403 Forbidden エラー

ロールが正しく設定されているか確認してください：

```bash
# JWTトークンをデコードして確認
echo $TOKEN | cut -d'.' -f2 | base64 -d 2>/dev/null | jq .
```

`resource_access.news_app_client.roles` に適切なロールが含まれているか確認してください。

### 401 Unauthorized エラー

- トークンの有効期限が切れていないか確認
- トークンが正しく取得できているか確認
- Keycloakの設定が正しいか確認

### ユーザーが作成されない

- Keycloakが完全に起動しているか確認（`docker-compose logs keycloak`）
- `setup-keycloak-users.sh` を再実行
- 手動でKeycloak管理コンソールから作成

## データベースの確認

記事データを直接確認したい場合：

```bash
docker-compose exec postgres-app psql -U appuser -d appdb -c "SELECT id, title, type, author FROM articles;"
```

## まとめ

このAPIは、Keycloakを使用したRBACを実装しており、以下の機能を提供します：

- ✅ ロールベースのアクセス制御
- ✅ JWT認証
- ✅ 通常記事とプレミアム記事の分離
- ✅ 自動的なサンプルデータ生成
- ✅ RESTful API設計

詳細な情報は、メインのREADME.mdを参照してください。
