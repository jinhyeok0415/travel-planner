<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="오류"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="alert alert-danger">
  <h5>처리 중 오류가 발생했습니다.</h5>
  <p class="mb-0">DB 연결과 config.properties 설정을 확인하세요. (<c:out value="${pageContext.exception.message}"/>)</p>
</div>
<a class="btn btn-secondary" href="<c:url value='/home'/>">홈으로</a>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
