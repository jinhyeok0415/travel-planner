# 설계 문서

## 1. 요구사항 분석
### 주요 기능 (보고서 1.2)
| 번호 | 기능명 | 기능 설명 |
|---|---|---|
| 1 | 관광 데이터 수집 | 지역·유형·건수를 선택해 TourAPI에서 관광지를 받아 JSON을 파싱하고 DB에 저장한다. content_id 기준으로 중복 저장을 막고 갱신한다. |
| 2 | 관광지 검색·분류 | 키워드(이름·주소), 지역, 유형으로 필터링하고 이름순·인기순·최근 수정순으로 정렬하며 페이징한다. |
| 3 | 관광지 상세·즐겨찾기 | 상세 정보(주소·연락처·소개글·지도 링크)를 보여주고, 즐겨찾기를 토글하며 즐겨찾기 목록을 제공한다. |
| 4 | 여행 일정 관리 | 여행 일정(제목·기간)을 만들고 일차별로 장소를 담거나 제거한다. 같은 장소 중복과 기간 밖 일차를 막는다. |
| 5 | 통계·추천 | 지역별·유형별 장소 수를 집계해 비율로 보여주고, 조회수·즐겨찾기·일정 포함 횟수로 점수를 계산해 추천 순위를 제공한다. |

### 화면 목록
홈(`home.jsp`) / 관광지 검색·즐겨찾기(`places.jsp`) / 상세(`detail.jsp`) / 일정 목록(`trips.jsp`) / 일정 상세(`trip-detail.jsp`) / 통계·추천(`stats.jsp`) / 데이터 수집(`collect.jsp`) / 오류(`error.jsp`)

## 2. 설계
### 시스템 구성도
```mermaid
flowchart LR
  B[브라우저] -->|HTTP| S[Servlet<br/>controller]
  S --> J[JSP + JSTL<br/>views]
  S --> SV[Service<br/>CollectService / TourApiClient]
  S --> D[DAO<br/>PlaceDAO, FavoriteDAO, TripDAO]
  SV -->|HttpClient + Gson| API[(한국관광공사<br/>TourAPI)]
  SV --> D
  D -->|JDBC| DB[(MySQL)]
  J --> B
```

### 패키지 구조
| 패키지 | 클래스 | 역할 |
|---|---|---|
| controller | HomeServlet, PlaceListServlet, PlaceDetailServlet, FavoriteServlet, TripServlet, StatsServlet, CollectServlet, EncodingFilter | 요청 처리, 모델 준비, JSP 포워드 |
| model | ApiItem, Place, PlaceSearch, TripPlan, TripItem | API 응답 DTO와 화면/DB 모델 |
| dao | PlaceDAO, FavoriteDAO, TripDAO | JDBC SQL 처리 |
| service | TourApiClient, CollectService | API 호출·파싱·변환, 수집 작업 |
| util | Config, DBUtil, Codes, Params | 설정 로딩, DB 연결, 코드표, 파라미터 처리 |
| webapp/WEB-INF/views | *.jsp, common/*.jspf | 화면 |

### DB 테이블
| 테이블 | 주요 필드 | 저장 데이터 |
|---|---|---|
| tour_place | content_id(PK), title, addr1, area_code, content_type_id, first_image, map_x/y, overview, view_count | API로 수집한 관광지 |
| favorite | id, content_id(UNIQUE, FK) | 즐겨찾기 |
| trip_plan | id, title, start_date, end_date | 여행 일정 |
| trip_item | id, plan_id(FK), content_id(FK), day_no, memo, UNIQUE(plan_id, content_id) | 일정에 담은 장소 |

### ERD
```mermaid
erDiagram
  tour_place ||--o| favorite : "즐겨찾기"
  trip_plan ||--o{ trip_item : "포함"
  tour_place ||--o{ trip_item : "담김"
  tour_place {
    varchar content_id PK
    varchar title
    varchar addr1
    int area_code
    int content_type_id
    varchar first_image
    double map_x
    double map_y
    text overview
    int view_count
  }
  favorite {
    int id PK
    varchar content_id FK
  }
  trip_plan {
    int id PK
    varchar title
    date start_date
    date end_date
  }
  trip_item {
    int id PK
    int plan_id FK
    varchar content_id FK
    int day_no
    varchar memo
  }
```
