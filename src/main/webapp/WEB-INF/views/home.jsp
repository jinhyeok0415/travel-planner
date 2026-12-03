<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="홈"/>
<c:set var="backPath" value="/home"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="tp-hero">
  <div class="tp-hero-copy">
    <div class="tp-eyebrow">국내 여행 정보 · 일정 관리</div>
    <h1>가고 싶은 곳을 찾고,<br>하루씩 계획하세요.</h1>
    <p class="lead">전국 관광지를 지역과 유형으로 좁혀 보고, 마음에 드는 곳은 일정에 바로 담을 수 있습니다.</p>
    <form class="tp-search" action="<c:url value='/places'/>" method="get">
      <input class="form-control form-control-lg" name="q" placeholder="관광지명 또는 주소 (예: 해운대)" aria-label="검색어">
      <button class="btn btn-primary btn-lg">검색</button>
    </form>
  </div>

  <%-- 일정 화면 정지 컷(장식). 창은 오른쪽·아래로 잘리고 위성 카드가 창 모서리에 걸친다 --%>
  <div class="tp-stage" aria-hidden="true">
    <div class="tp-win">
      <div class="tp-win-bar"><i></i><i></i><i></i><span class="tp-win-title">제주 3박 4일</span></div>
      <div class="tp-win-body">
        <div class="tp-win-side">
          <span class="tp-bar" style="width:70%"></span><span class="tp-bar" style="width:52%"></span>
          <span class="tp-bar" style="width:64%"></span><span class="tp-bar" style="width:45%"></span>
        </div>
        <div class="tp-win-main">
          <div class="tp-day">1일차</div>
          <div class="tp-row is-focus"><i class="bi bi-geo-alt-fill"></i><span class="tp-name">성산일출봉</span><span class="tp-bar" style="width:100%"></span></div>
          <div class="tp-row"><i class="bi bi-geo-alt-fill"></i><span class="tp-bar" style="width:60%"></span><span class="tp-bar" style="width:100%"></span></div>
          <div class="tp-row"><i class="bi bi-geo-alt-fill"></i><span class="tp-bar" style="width:72%"></span><span class="tp-bar" style="width:100%"></span></div>
          <div class="tp-day">2일차</div>
          <div class="tp-row"><i class="bi bi-geo-alt-fill"></i><span class="tp-name">협재 해수욕장</span><span class="tp-bar" style="width:100%"></span></div>
          <div class="tp-row"><i class="bi bi-geo-alt-fill"></i><span class="tp-bar" style="width:52%"></span><span class="tp-bar" style="width:100%"></span></div>
          <div class="tp-row"><i class="bi bi-geo-alt-fill"></i><span class="tp-bar" style="width:66%"></span><span class="tp-bar" style="width:100%"></span></div>
        </div>
      </div>
    </div>
    <div class="tp-sat"><i class="bi bi-check-circle-fill"></i>일정에 추가했습니다</div>
  </div>
</section>

<div class="tp-stats">
  <div class="tp-stat"><div class="n">${total}</div><div class="l">수집된 장소</div></div>
  <div class="tp-stat"><div class="n">${favCount}</div><div class="l">즐겨찾기</div></div>
  <div class="tp-stat"><div class="n">${planCount}</div><div class="l">여행 일정</div></div>
</div>

<h2 class="tp-section-title">지역별 둘러보기</h2>
<div class="tp-chips">
  <c:forEach var="a" items="${areas}">
    <a class="tp-chip" href="<c:url value='/places'><c:param name='area' value='${a.key}'/></c:url>">${a.value}</a>
  </c:forEach>
</div>

<h2 class="tp-section-title">추천 장소</h2>
<c:choose>
  <c:when test="${empty recommended}">
    <div class="alert alert-info">아직 수집된 데이터가 없습니다. 서버 시작 시 자동 수집이 진행 중일 수 있으니 잠시 후 새로고침하세요.</div>
  </c:when>
  <c:otherwise>
    <div class="row row-cols-1 row-cols-sm-2 row-cols-lg-3 g-3">
      <c:forEach var="p" items="${recommended}"><%@ include file="/WEB-INF/views/common/card.jspf" %></c:forEach>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
