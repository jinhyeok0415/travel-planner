<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${p.title}"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:choose>
  <c:when test="${param.msg == 'added'}"><div class="alert alert-success">일정에 추가했습니다.</div></c:when>
  <c:when test="${param.msg == 'dup'}"><div class="alert alert-warning">이미 해당 일정에 담긴 장소입니다.</div></c:when>
  <c:when test="${param.msg == 'badday'}"><div class="alert alert-danger">일차가 여행 기간을 벗어났거나 일정이 올바르지 않습니다.</div></c:when>
</c:choose>

<div class="row g-4">
  <div class="col-lg-7">
    <div class="card overflow-hidden">
      <c:if test="${not empty p.firstImage}"><img class="detail-hero" src="${p.firstImage}" alt=""></c:if>
      <div class="card-body">
        <span class="badge text-bg-primary">${p.areaName}</span>
        <span class="badge text-bg-secondary">${p.typeName}</span>
        <h1 class="h3 mt-2"><c:out value="${p.title}"/></h1>
        <div class="detail-info">
          <c:if test="${not empty p.addr1}"><div><i class="bi bi-geo-alt-fill"></i><c:out value="${p.addr1}"/></div></c:if>
          <c:if test="${not empty p.tel}"><div><i class="bi bi-telephone-fill"></i><c:out value="${p.tel}"/></div></c:if>
          <div><i class="bi bi-eye-fill"></i>조회 ${p.viewCount}</div>
        </div>
        <hr>
        <c:choose>
          <c:when test="${not empty p.overviewText}"><%-- 소개글은 HTML 태그를 포함할 수 있어 이스케이프해 출력 --%><p style="white-space:pre-line"><c:out value="${p.overviewText}"/></p></c:when>
          <c:otherwise><p class="text-muted">소개글이 없습니다.</p></c:otherwise>
        </c:choose>
        <div class="d-flex flex-wrap align-items-center gap-2 mt-2">
          <c:choose>
            <c:when test="${p.hasCoords}">
              <a class="btn btn-outline-secondary btn-sm" target="_blank" rel="noopener noreferrer" href="${p.mapUrl}"><i class="bi bi-map me-1"></i>지도에서 보기</a>
              <a class="btn btn-outline-secondary btn-sm" target="_blank" rel="noopener noreferrer" href="${p.routeUrl}"><i class="bi bi-signpost-split me-1"></i>길찾기</a>
            </c:when>
            <c:otherwise>
              <a class="btn btn-outline-secondary btn-sm" target="_blank" rel="noopener noreferrer" href="${p.searchUrl}"><i class="bi bi-search me-1"></i>지도에서 검색</a>
              <span class="small text-muted">정확한 좌표가 제공되지 않아 ${empty p.addr1 ? '이름으로' : '주소로'} 검색합니다.</span>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </div>
  </div>

  <div class="col-lg-5"><div class="detail-side">
    <form method="post" action="<c:url value='/favorite'/>" class="mb-3">
      <input type="hidden" name="id" value="${p.contentId}">
      <input type="hidden" name="back" value="/place?id=${p.contentId}">
      <button class="btn ${p.favorite ? 'btn-warning' : 'btn-outline-warning'} w-100"><i class="bi ${p.favorite ? 'bi-star-fill' : 'bi-star'} me-1"></i>${p.favorite ? '즐겨찾기 해제' : '즐겨찾기 추가'}</button>
    </form>

    <div class="card">
      <div class="card-header">여행 일정에 담기</div>
      <div class="card-body">
        <c:choose>
          <c:when test="${empty plans}">
            <p class="text-muted">만들어 둔 일정이 없습니다.</p>
            <a class="btn btn-primary btn-sm" href="<c:url value='/trips'/>">일정 만들기</a>
          </c:when>
          <c:otherwise>
            <form method="post" action="<c:url value='/trips'/>">
              <input type="hidden" name="action" value="add">
              <input type="hidden" name="contentId" value="${p.contentId}">
              <div class="mb-2">
                <label class="form-label">일정</label>
                <select class="form-select" name="planId">
                  <c:forEach var="t" items="${plans}"><option value="${t.id}"><c:out value="${t.title}"/> (${t.days}일)</option></c:forEach>
                </select>
              </div>
              <div class="mb-2"><label class="form-label">몇 일차</label><input class="form-control" type="number" name="day" value="1" min="1" required></div>
              <div class="mb-3"><label class="form-label">메모</label><input class="form-control" name="memo" maxlength="200"></div>
              <button class="btn btn-primary w-100">일정에 추가</button>
            </form>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div></div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
