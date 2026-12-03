<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${favMode ? '즐겨찾기' : '관광지 검색'}"/>
<c:set var="base" value="${favMode ? '/favorites' : '/places'}"/>
<%-- 즐겨찾기 토글 후 현재 검색 조건 그대로 돌아오기 위한 경로 --%>
<c:set var="backPath" value="${base}?q=${s.keyword}&area=${s.areaCode}&type=${s.contentTypeId}&sort=${s.sort}&page=${s.page}"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1 class="tp-page-title"><i class="bi ${favMode ? 'bi-star-fill' : 'bi-search'}"></i>${favMode ? '즐겨찾기' : '관광지 검색'}</h1>
<form class="tp-filter row g-2" method="get" action="<c:url value='${base}'/>">
  <div class="col-md-4"><input class="form-control" name="q" value="<c:out value='${s.keyword}'/>" placeholder="이름·주소 검색"></div>
  <div class="col-md-2">
    <select class="form-select" name="area">
      <option value="0">전체 지역</option>
      <c:forEach var="a" items="${areas}"><option value="${a.key}" ${s.areaCode == a.key ? 'selected' : ''}>${a.value}</option></c:forEach>
    </select>
  </div>
  <div class="col-md-2">
    <select class="form-select" name="type">
      <option value="0">전체 유형</option>
      <c:forEach var="t" items="${types}"><option value="${t.key}" ${s.contentTypeId == t.key ? 'selected' : ''}>${t.value}</option></c:forEach>
    </select>
  </div>
  <div class="col-md-2">
    <select class="form-select" name="sort">
      <option value="title" ${s.sort == 'title' ? 'selected' : ''}>이름순</option>
      <option value="popular" ${s.sort == 'popular' ? 'selected' : ''}>인기순(조회수)</option>
      <option value="latest" ${s.sort == 'latest' ? 'selected' : ''}>최근 수정순</option>
    </select>
  </div>
  <div class="col-md-2 d-grid"><button class="btn btn-primary">검색</button></div>
</form>

<p class="text-muted small mb-3">총 <strong class="text-body">${total}</strong>건 · ${s.page} / ${totalPages} 페이지</p>

<c:choose>
  <c:when test="${empty places}">
    <div class="alert alert-warning">조건에 맞는 장소가 없습니다.</div>
  </c:when>
  <c:otherwise>
    <div class="row row-cols-1 row-cols-sm-2 row-cols-lg-3 row-cols-xl-4 g-3">
      <c:forEach var="p" items="${places}"><%@ include file="/WEB-INF/views/common/card.jspf" %></c:forEach>
    </div>

    <nav class="mt-4"><ul class="pagination justify-content-center flex-wrap">
      <c:forEach var="i" begin="1" end="${totalPages}">
        <li class="page-item ${i == s.page ? 'active' : ''}">
          <a class="page-link" href="<c:url value='${base}'><c:param name='q' value='${s.keyword}'/><c:param name='area' value='${s.areaCode}'/><c:param name='type' value='${s.contentTypeId}'/><c:param name='sort' value='${s.sort}'/><c:param name='page' value='${i}'/></c:url>">${i}</a>
        </li>
      </c:forEach>
    </ul></nav>
  </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
