<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="데이터 수집"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<h1 class="tp-page-title"><i class="bi bi-cloud-arrow-down-fill"></i>TourAPI 데이터 수집</h1>
<c:if test="${not empty message}"><div class="alert alert-success"><c:out value="${message}"/></div></c:if>
<c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>

<div class="card"><div class="card-body">
  <p class="text-muted">지역과 유형을 고르면 한국관광공사 API에서 목록을 받아 DB에 저장합니다. 이미 저장된 장소는 중복 저장되지 않고 갱신됩니다.</p>
  <form class="row g-3" method="post" action="<c:url value='/collect'/>">
    <div class="col-md-4"><label class="form-label">지역</label>
      <select class="form-select" name="area"><c:forEach var="a" items="${areas}"><option value="${a.key}">${a.value}</option></c:forEach></select></div>
    <div class="col-md-4"><label class="form-label">유형</label>
      <select class="form-select" name="type"><c:forEach var="t" items="${types}"><option value="${t.key}">${t.value}</option></c:forEach></select></div>
    <div class="col-md-2"><label class="form-label">건수(1~200)</label>
      <input class="form-control" type="number" name="rows" value="50" min="1" max="200"></div>
    <div class="col-md-2 d-grid align-items-end"><button class="btn btn-primary mt-auto">수집 실행</button></div>
  </form>
</div></div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
