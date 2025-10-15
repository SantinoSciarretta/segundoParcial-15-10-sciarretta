<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 21:18
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html; charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head><title>Error de login</title></head>
<body>
<h1>Error de inicio de sesión</h1>

<c:choose>
    <c:when test="${param.code == 'invalid'}">
        <p style="color:red;">Usuario o contraseña inválidos.</p>
    </c:when>
    <c:otherwise>
        <p style="color:red;">No pudimos autenticarte.</p>
    </c:otherwise>
</c:choose>

<p><a href="${pageContext.request.contextPath}/login">Volver al login</a></p>
</body>
</html>

