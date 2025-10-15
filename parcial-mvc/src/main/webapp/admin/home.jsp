<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 00:20
  To change this template use File | Settings | File Templates.
--%>

<%--
  Muestra el panel principal de administración si el usuario logueado tiene rol ADMIN.
  Desde aca se accede a las secciones ABM de Camiones, Choferes y Viajes.
  Si el usuario no tiene permisos o no hay sesión activa, muestra mensaje de acceso no autorizado.
--%>

<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page isELIgnored="false" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Admin | Home</title>
</head>
<body>

 <c:choose>
    <c:when test="${not empty sessionScope.user and sessionScope.rol eq 'ADMIN'}">
        <h1>Panel de Administración</h1>
        <p>
            Usuario:
            <strong><c:out value="${sessionScope.user.username}"/></strong>
            | Rol: <c:out value="${sessionScope.rol}"/>
        </p>
        <hr/>

        <h3>Secciones</h3>
        <ul>
            <li><a href="${pageContext.request.contextPath}/camiones?op=listar">ABM Camiones</a></li>
            <li><a href="${pageContext.request.contextPath}/choferes?op=listar">ABM Choferes</a></li>
            <li><a href="${pageContext.request.contextPath}/viajes?op=nuevo">Alta de Viaje</a></li>
            <li><a href="${pageContext.request.contextPath}/viajes?op=listar">Listado de Viajes</a></li>
        </ul>

        <hr/>
        <p><a href="${pageContext.request.contextPath}/logout">Cerrar sesión</a></p>
    </c:when>

    <c:otherwise>
        <h2>Acceso no autorizado</h2>
        <p><a href="${pageContext.request.contextPath}/loginServlet">Ir al login</a></p>
    </c:otherwise>
</c:choose>

</body>
</html>



