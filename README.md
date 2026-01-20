# Java Socket Product 조회 서버/클라이언트

Java Socket 기반으로 구현한 **상품(Product) 조회 Client/Server 프로그램**입니다.
클라이언트가 `get {id}` 형태로 입력하면, 서버가 JSON 요청을 파싱해 MySQL(DB)에서 `product_tb`를 조회한 뒤 JSON으로 응답합니다.

## 주요 기능

- **Socket 통신**: `client.MyClient` ↔ `server.MyServer` (포트 `20000`)
- **JSON 규약**: `dto.RequestDTO`, `dto.ResponseDTO` + Gson
- **DB 연동**: JDBC(MySQL Connector)로 `product_tb` 조회
- **상품 상세 조회**: `get {id}`
- **예외 처리**: 실패 시 `msg`에 에러 메시지를 담아 응답

## 프로젝트 구조(핵심)

```text
src/main/java
├─ client
│  └─ MyClient.java
├─ dto
│  ├─ RequestDTO.java
│  └─ ResponseDTO.java
└─ server
   ├─ DBConnection.java
   ├─ MyServer.java
   ├─ Product.java
   ├─ ProductRepository.java
   ├─ ProductService.java
   └─ ProductServiceInterface.java (현재는 미사용)
```

## 동작 방식

### 1) 클라이언트 입력

클라이언트 콘솔에서 아래처럼 입력합니다.

```text
get 1
```

`exit`를 입력하면 클라이언트가 종료됩니다.

### 2) 클라이언트 → 서버 요청(JSON)

클라이언트는 위 입력을 다음 JSON 형태로 만들어 서버에 전송합니다.

```json
{
  "method": "get",
  "querystring": { "id": 1 },
  "body": null
}
```

### 3) 서버 처리 흐름

- Socket으로 JSON 문자열 1줄 수신
- Gson으로 `RequestDTO`로 역직렬화
- `ProductService.findById(id)` → `ProductRepository.findById(id)`
- JDBC로 `product_tb`에서 조회
- 성공 시 `ResponseDTO("ok", product)` 형태로 응답
- 실패 시 `ResponseDTO(에러메시지, null)` 형태로 응답

### 4) 서버 → 클라이언트 응답(JSON) 예시

- **성공 예시**

```json
{
  "msg": "ok",
  "body": { "id": 1, "name": "apple", "price": 1000, "qty": 10 }
}
```

- **실패 예시(해당 id 없음)**

```json
{
  "msg": "id를 찾을 수 없습니다.",
  "body": null
}
```

## DB 준비(MySQL)

이 프로젝트는 `server.DBConnection`에서 아래 정보로 MySQL 접속을 시도합니다.

- **DB**: `productdb`
- **테이블**: `product_tb`
- **URL**: `jdbc:mysql://localhost:3306/productdb`
- **계정**: `root`
- **비밀번호**: `server/DBConnection.java`에 하드코딩되어 있음

아래 SQL로 DB/테이블/샘플 데이터를 준비하세요.

```sql
CREATE DATABASE IF NOT EXISTS productdb;
USE productdb;

CREATE TABLE IF NOT EXISTS product_tb (
  id INT PRIMARY KEY,
  name VARCHAR(50),
  price INT,
  qty INT
);

INSERT INTO product_tb(id, name, price, qty)
VALUES (1, 'apple', 1000, 10)
ON DUPLICATE KEY UPDATE name=VALUES(name), price=VALUES(price), qty=VALUES(qty);
```

## 실행 방법

### 방법 A) IDE(IntelliJ)로 실행(권장)

1. `server.MyServer`를 먼저 실행합니다. (콘솔에 `[server] waiting 20000...` 출력)
2. `client.MyClient`를 실행합니다.
3. 클라이언트 콘솔에서 `get 1` 같은 명령을 입력합니다.

### 방법 B) Gradle로 빌드 후 실행

이 프로젝트는 `application` 플러그인 설정이 없어서 `gradlew run`은 기본으로 제공되지 않습니다.
우선 빌드만 수행하려면:

```bash
./gradlew clean build
```

실행은 IDE 방식이 가장 간단합니다(특히 의존성 classpath 설정 때문에).
