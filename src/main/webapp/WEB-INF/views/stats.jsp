<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- 요청에 Accept-Language 가 없으면 JSTL 이 서식 없이 값을 그대로 출력하므로 로케일을 고정 --%>
<fmt:setLocale value="ko_KR"/>
<c:set var="pageTitle" value="통계·추천"/>
<c:set var="backPath" value="/stats?area=${area}"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<h1 class="tp-page-title"><i class="bi bi-bar-chart-fill"></i>통계 · 추천</h1>

<c:if test="${total == 0}"><div class="alert alert-info">수집된 데이터가 없습니다. 서버 시작 시 자동 수집이 진행 중일 수 있으니 잠시 후 새로고침하세요.</div></c:if>

<div class="row g-4 mb-4">
  <div class="col-md-6"><div class="card h-100"><div class="card-header">지역별 장소 수</div><div class="card-body">
    <c:forEach var="e" items="${byArea}">
      <div class="d-flex align-items-center mb-1">
        <div style="width:60px">${e.key}</div>
        <div class="progress flex-grow-1" style="height:18px"><div class="progress-bar" style="width:${e.value * 100 / total}%"></div></div>
        <div class="ms-2 small" style="width:90px">${e.value}건 (<fmt:formatNumber value="${e.value / total}" type="percent" maxFractionDigits="1"/>)</div>
      </div>
    </c:forEach>
  </div></div></div>
  <div class="col-md-6"><div class="card h-100"><div class="card-header">유형별 장소 수</div><div class="card-body">
    <c:forEach var="e" items="${byType}">
      <div class="d-flex align-items-center mb-1">
        <div style="width:110px">${e.key}</div>
        <div class="progress flex-grow-1" style="height:18px"><div class="progress-bar bg-success" style="width:${e.value * 100 / total}%"></div></div>
        <div class="ms-2 small" style="width:90px">${e.value}건 (<fmt:formatNumber value="${e.value / total}" type="percent" maxFractionDigits="1"/>)</div>
      </div>
    </c:forEach>
  </div></div></div>
</div>

<div class="card">
  <div class="card-header d-flex justify-content-between align-items-center">
    <span>추천 순위 TOP 10 <small class="text-muted">(점수 = 조회수 + 즐겨찾기 5 + 일정 포함 3×횟수 + 이미지 1)</small></span>
    <form method="get" class="m-0">
      <select class="form-select form-select-sm" name="area" onchange="this.form.submit()">
        <option value="0">전체 지역</option>
        <c:forEach var="a" items="${areas}"><option value="${a.key}" ${area == a.key ? 'selected' : ''}>${a.value}</option></c:forEach>
      </select>
    </form>
  </div>
  <div class="card-body">
    <c:if test="${empty ranking}"><p class="text-muted mb-0">해당 지역의 데이터가 없습니다.</p></c:if>
    <div class="row row-cols-1 row-cols-md-3 g-3">
      <c:forEach var="p" items="${ranking}"><%@ include file="/WEB-INF/views/common/card.jspf" %></c:forEach>
    </div>
  </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
