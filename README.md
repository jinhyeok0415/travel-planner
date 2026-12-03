# 국내 여행 플래너 (Travel Planner)

한국관광공사 TourAPI로 관광지 데이터를 수집해 MySQL에 저장하고, 검색·필터·정렬·통계·추천과 여행 일정 관리를 제공하는 JSP/Servlet 웹 서비스.
(대진대학교 웹프로그래밍 중간 과제)

## 기술 스택
Java 17 · Maven(war) · Servlet/JSP/JSTL (Tomcat 10.1, `jakarta.*`) · JDBC + MySQL 8 · Gson · Bootstrap 5(CDN)

> **Tomcat 9 를 쓰는 경우** `jakarta.*` 를 `javax.*` 로 바꿔야 한다: Java 소스의 `import jakarta.servlet...` → `javax.servlet...`,
> web.xml 의 네임스페이스/버전(`javax` 3.1/4.0), JSTL 태그 URI(`jakarta.tags.core` → `http://java.sun.com/jsp/jstl/core`),
> pom.xml 의 servlet-api/JSTL 의존성(4.0.1 / `javax.servlet:jstl:1.2`). 기본 설정은 **Tomcat 10.1** 기준이다.

## 실행 방법

### 1) MySQL 스키마 적용
```
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/sample_data.sql   # (선택) API 키 없이 화면만 볼 때
```

### 2) 설정 파일
1. [공공데이터포털](https://www.data.go.kr)에서 **한국관광공사_국문 관광정보 서비스** 활용 신청 후 인증키 발급
2. `src/main/resources/config.properties.example` 을 같은 폴더에 `config.properties` 로 복사
3. DB 비밀번호와 `tour.api.key` 입력. `config.properties` 는 `.gitignore` 로 제외되어 있다.
4. API 서비스 버전이 다르면 `tour.api.base` 만 수정한다. (기본: `.../B551011/KorService2`, 오퍼레이션 `areaBasedList2`, `detailCommon2`)

### 3-A) VSCode 에서 실행
1. JDK 17+, Maven, Tomcat 10.1 설치. 확장: *Extension Pack for Java*, *Community Server Connectors*(또는 Tomcat for Java)
2. 터미널에서 `mvn clean package` → `target/travel-planner.war` 생성
3. war 를 Tomcat 의 `webapps/` 에 복사하고 `bin/startup.bat` 실행, 또는 서버 확장에서 war 를 추가해 Start
4. 브라우저에서 `http://localhost:8080/travel-planner/`

### 3-B) Eclipse 에서 실행
1. Eclipse IDE for Enterprise Java and Web Developers, Tomcat 10.1 서버 등록(Window > Preferences > Server > Runtime Environments)
2. **File > Import > Maven > Existing Maven Projects** 에서 이 폴더 선택
3. 프로젝트 우클릭 > **Run As > Run on Server** > Tomcat 10.1
4. 브라우저에서 `http://localhost:8080/travel-planner/` (Context Path 가 다르면 해당 경로)

### 4) 첫 사용 (데이터 수집)
수집한 데이터는 MySQL 에 저장되므로 **서버를 껐다 켜도 그대로 사용**된다. 시작할 때마다 수집하지 않는다(`collect.onstart=false`, 기본값).

- 처음 한 번만 수집하려면 `config.properties` 에서 `collect.onstart=true` 로 두고 서버를 시작한 뒤, 수집이 끝나면 다시 `false` 로 되돌린다. (전 지역 × 유형을 수백 번 호출하므로 공공데이터포털의 일일 요청 한도를 소진할 수 있다.)
- 또는 주소창에 `/collect` 를 입력해 지역·유형을 골라 수동으로 수집한다.

## 기능
| 기능 | 경로 |
|---|---|
| 데이터 수집 (API → DB, 중복 방지 upsert) | `/collect` |
| 관광지 검색·지역/유형 필터·정렬·페이징 | `/places` |
| 관광지 상세 (소개글 지연 로딩) | `/place?id=` |
| 즐겨찾기 | `/favorite`, `/favorites` |
| 여행 일정 관리 (일정·일차별 장소) | `/trips` |
| 통계·추천 순위 | `/stats` |

## 구조
```
src/main/java/com/travelplanner
  controller/  Servlet, Filter        model/  DTO (ApiItem, Place, ...)
  dao/         JDBC                   service/ TourApiClient, CollectService
  util/        Config, DBUtil, Codes, Params
src/main/webapp/WEB-INF/views   JSP (JSTL/EL)
sql/  schema.sql, sample_data.sql      docs/  설계·테스트·AI 활용 기록
```

## GitHub 업로드
```
git init && git add . && git commit -m "init"
git remote add origin <저장소 URL> && git push -u origin main
```
`git status` 에서 `config.properties` 가 목록에 없는지 먼저 확인한다.

## 알려진 한계
- 로그인 없이 한 명이 쓰는 구조(즐겨찾기·일정은 전역).
- DB 커넥션 풀 없이 요청마다 연결(과제 규모 기준).
