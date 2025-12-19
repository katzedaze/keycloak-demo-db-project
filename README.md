# Keycloak Demo with PostgreSQL

Dockerを使用したKeycloak、Spring Boot、PostgreSQL、pgAdmin、Mailhogの開発環境です。

## 技術スタック

- **Keycloak**: 26.4.7 (認証・認可サーバー)
- **Spring Boot**: 4.0.1
- **PostgreSQL**: 18.1 (Keycloak用とアプリケーション用の2つのインスタンス)
- **pgAdmin**: 9.10 (データベース管理ツール)
- **Mailhog**: latest (メール開発ツール)
- **Java**: 25

## アーキテクチャ

```text
┌─────────────────────────────────────────────────────────────┐
│                    Docker Compose Network                   │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐   │
│  │  Keycloak    │    │ Spring Boot  │    │   Mailhog    │   │
│  │   :8080      │◄───┤   App :8081  │◄───┤   :8025      │   │
│  └──────┬───────┘    └──────┬───────┘    └──────────────┘   │
│         │                   │                               │
│         ▼                   ▼                               │
│  ┌──────────────┐    ┌──────────────┐                       │
│  │ PostgreSQL   │    │ PostgreSQL   │                       │
│  │  (Keycloak)  │    │   (App DB)   │                       │
│  │   :5433      │    │   :5432      │                       │
│  └──────────────┘    └──────┬───────┘                       │
│                             │                               │
│                             ▼                               │
│                      ┌──────────────┐                       │
│                      │   pgAdmin    │                       │
│                      │    :5050     │                       │
│                      └──────────────┘                       │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

## セットアップ

### 前提条件

- Docker Desktop がインストールされていること
- Docker Compose がインストールされていること

### 起動方法

1. リポジトリをクローンまたはダウンロード

2. プロジェクトのルートディレクトリで以下のコマンドを実行

```bash
docker-compose up -d
```

3. すべてのサービスが起動するまで待機（初回は数分かかる場合があります）

```bash
docker-compose ps
```

### サービスのアクセス情報

| サービス | URL | 認証情報 |
|---------|-----|---------|
| Keycloak Admin Console | <http://localhost:8080> | admin / admin |
| Spring Boot App | <http://localhost:8081> | JWT認証が必要 |
| pgAdmin | <http://localhost:5050> | <admin@example.com> / admin |
| Mailhog Web UI | <http://localhost:8025> | 認証不要 |
| PostgreSQL (App) | localhost:5432 | appuser / apppassword |
| PostgreSQL (Keycloak) | localhost:5433 | keycloak / keycloak |

## pgAdminの設定

1. <http://localhost:5050> にアクセス
2. `admin@example.com` / `admin` でログイン
3. 新しいサーバーを追加:

### アプリケーションDB

- Name: `App Database`
- Host: `postgres-app`
- Port: `5432`
- Username: `appuser`
- Password: `apppassword`

### KeycloakDB

- Name: `Keycloak Database`
- Host: `postgres-keycloak`
- Port: `5432`
- Username: `keycloak`
- Password: `keycloak`

## Keycloakの設定

### 1. Realmの作成（オプション）

デフォルトでは`master` realmを使用していますが、新しいrealmを作成することをお勧めします：

1. <http://localhost:8080> にアクセス
2. 左上の「master」をクリックして「Create realm」を選択
3. Realm名を入力（例: `demo`）して作成

### 2. クライアントの作成

1. Clients → Create client
2. Client ID: `spring-app`
3. Client authentication: ON
4. Valid redirect URIs: `http://localhost:8081/*`
5. Web origins: `http://localhost:8081`

### 3. ユーザーの作成

1. Users → Add user
2. ユーザー情報を入力して保存
3. Credentials タブでパスワードを設定

### 4. アクセストークンの取得

```bash
curl -X POST http://localhost:8080/realms/master/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=spring-app" \
  -d "client_secret=YOUR_CLIENT_SECRET" \
  -d "grant_type=password" \
  -d "username=YOUR_USERNAME" \
  -d "password=YOUR_PASSWORD"
```

## Spring Boot APIの使用方法

### パブリックエンドポイント（認証不要）

```bash
# ヘルスチェック
curl http://localhost:8081/api/public/health

# アプリケーション情報
curl http://localhost:8081/api/public/info
```

### 保護されたエンドポイント（JWT認証が必要）

```bash
# 全ユーザーの取得
curl -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  http://localhost:8081/api/users

# ユーザーの作成
curl -X POST \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","name":"Test User"}' \
  http://localhost:8081/api/users

# 特定ユーザーの取得
curl -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  http://localhost:8081/api/users/1

# ユーザーの削除
curl -X DELETE \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  http://localhost:8081/api/users/1
```

## Mailhogの使用方法

Spring Bootアプリケーションから送信されたメールは、Mailhogで確認できます：

1. <http://localhost:8025> にアクセス
2. 送信されたメールが表示されます

アプリケーションからメールを送信する場合の設定は、`application.yaml`に既に含まれています。

## 開発

### ローカルでの実行

```bash
cd keycloak-db
./mvnw spring-boot:run
```

環境変数を設定する場合：

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/appdb
export SPRING_DATASOURCE_USERNAME=appuser
export SPRING_DATASOURCE_PASSWORD=apppassword
export SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI=http://localhost:8080/realms/master
./mvnw spring-boot:run
```

### ビルド

```bash
cd keycloak-db
./mvnw clean package
```

### テスト

```bash
cd keycloak-db
./mvnw test
```

## トラブルシューティング

### コンテナが起動しない

```bash
# ログを確認
docker-compose logs

# 特定のサービスのログを確認
docker-compose logs spring-app
docker-compose logs keycloak

# すべて停止して再起動
docker-compose down
docker-compose up -d
```

### データベース接続エラー

- PostgreSQLコンテナが完全に起動するまで待つ
- ヘルスチェックを確認: `docker-compose ps`

### Keycloak接続エラー

- Keycloakが完全に起動するまで1-2分待つ
- `docker-compose logs keycloak` でログを確認

## クリーンアップ

### サービスの停止

```bash
docker-compose down
```

### データを含めて完全削除

```bash
docker-compose down -v
```

## ディレクトリ構造

```text
keycloak-demo-db-project/
├── docker-compose.yml
├── README.md
└── keycloak-db/
    ├── Dockerfile
    ├── .dockerignore
    ├── pom.xml
    ├── src/
    │   ├── main/
    │   │   ├── java/
    │   │   │   └── com/example/keycloak_db/
    │   │   │       ├── KeycloakDbApplication.java
    │   │   │       ├── config/
    │   │   │       │   └── SecurityConfig.java
    │   │   │       ├── controller/
    │   │   │       │   ├── PublicController.java
    │   │   │       │   └── UserController.java
    │   │   │       ├── dto/
    │   │   │       │   ├── CreateUserRequest.java
    │   │   │       │   └── UserDto.java
    │   │   │       ├── entity/
    │   │   │       │   └── User.java
    │   │   │       ├── repository/
    │   │   │       │   └── UserRepository.java
    │   │   │       └── service/
    │   │   │           └── UserService.java
    │   │   └── resources/
    │   │       └── application.yaml
    │   └── test/
    └── target/
```

## ライセンス

MIT License

## 参考リンク

- [Keycloak Documentation](https://www.keycloak.org/documentation)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/index.html)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [pgAdmin Documentation](https://www.pgadmin.org/docs/)
- [Mailhog GitHub](https://github.com/mailhog/MailHog)
