<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="여행 일정"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<h1 class="tp-page-title"><i class="bi bi-calendar2-week-fill"></i>여행 일정</h1>
<c:if test="${param.error == 'invalid'}"><div class="alert alert-danger">제목과 날짜를 확인하세요. 종료일은 시작일 이후여야 합니다.</div></c:if>

<div class="card mb-4"><div class="card-body">
  <form class="row g-2" method="post" action="<c:url value='/trips'/>">
    <input type="hidden" name="action" value="create">
    <div class="col-md-5"><input class="form-control" name="title" maxlength="100" placeholder="일정 제목 (예: 제주 3박 4일)" required></div>
    <div class="col-md-3"><input class="form-control" type="date" name="start" required></div>
    <div class="col-md-3"><input class="form-control" type="date" name="end" required></div>
    <div class="col-md-1 d-grid"><button class="btn btn-primary">추가</button></div>
  </form>
</div></div>

<c:choose>
  <c:when test="${empty plans}"><div class="alert alert-info">아직 일정이 없습니다. 위에서 새 일정을 만들어 보세요.</div></c:when>
  <c:otherwise>
    <div class="list-group shadow-sm overflow-hidden">
      <c:forEach var="t" items="${plans}">
        <div class="list-group-item d-flex justify-content-between align-items-center">
          <a class="text-decoration-none" href="<c:url value='/trips'><c:param name='id' value='${t.id}'/></c:url>">
            <strong><c:out value="${t.title}"/></strong>
            <span class="text-muted small ms-2">${t.startDate} ~ ${t.endDate} (${t.days}일) · 장소 ${t.itemCount}곳</span>
          </a>
          <form method="post" action="<c:url value='/trips'/>" class="m-0" onsubmit="return confirm('이 일정을 삭제할까요?');">
            <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${t.id}">
            <button class="btn btn-sm btn-outline-danger">삭제</button>
          </form>
        </div>
      </c:forEach>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
