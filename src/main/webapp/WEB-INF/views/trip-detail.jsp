<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${plan.title}"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<a href="<c:url value='/trips'/>" class="small text-decoration-none"><i class="bi bi-chevron-left"></i> 일정 목록</a>
<h1 class="tp-page-title mt-2 mb-1"><c:out value="${plan.title}"/></h1>
<p class="text-muted">${plan.startDate} ~ ${plan.endDate} (${plan.days}일) · 담은 장소 ${items.size()}곳</p>

<c:if test="${empty items}">
  <div class="alert alert-info">담은 장소가 없습니다. <a href="<c:url value='/places'/>">관광지 검색</a>에서 장소 상세로 들어가 일정에 추가하세요.</div>
</c:if>

<c:forEach var="d" begin="1" end="${plan.days}">
  <div class="card day-card mb-3">
    <div class="card-header"><span class="tp-dot">${d}</span>일차</div>
    <ul class="list-group list-group-flush">
      <c:set var="has" value="false"/>
      <c:forEach var="it" items="${items}">
        <c:if test="${it.dayNo == d}">
          <c:set var="has" value="true"/>
          <li class="list-group-item d-flex justify-content-between align-items-center">
            <div>
              <a class="text-decoration-none" href="<c:url value='/place'><c:param name='id' value='${it.place.contentId}'/></c:url>"><c:out value="${it.place.title}"/></a>
              <span class="badge text-bg-secondary ms-1">${it.place.areaName}</span>
              <c:if test="${not empty it.memo}"><div class="small text-muted"><i class="bi bi-pencil-fill me-1"></i><c:out value="${it.memo}"/></div></c:if>
            </div>
            <form method="post" action="<c:url value='/trips'/>" class="m-0">
              <input type="hidden" name="action" value="remove">
              <input type="hidden" name="planId" value="${plan.id}"><input type="hidden" name="itemId" value="${it.id}">
              <button class="btn btn-sm btn-outline-danger">제거</button>
            </form>
          </li>
        </c:if>
      </c:forEach>
      <c:if test="${!has}"><li class="list-group-item text-muted small">계획된 장소 없음</li></c:if>
    </ul>
  </div>
</c:forEach>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
