<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 17:22
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>Camiones</title></head>
<body>
<h1>Camiones</h1>

<p><a href="${pageContext.request.contextPath}/camiones?op=nuevo">+ Agregar camión</a></p>

<c:if test="${not empty error}">
    <p style="color:red"><c:out value="${error}"/></p>
</c:if>

<c:choose>
    <c:when test="${empty camiones}">
        <p>No hay camiones cargados.</p>
    </c:when>
    <c:otherwise>
        <ul>
            <c:forEach var="c" items="${camiones}">
                <li>
                    id=${c.id} | dominio=${c.dominio} | ${c.marca} ${c.modelo} | ton=${c.toneladasmax} | tanque=${c.tanqueLitros}L | cons=${c.consumoLitrosPorKm} L/km | estado=${c.estado}
                    [ <a href="${pageContext.request.contextPath}/camiones?op=formModificar&id=${c.id}">modificar</a> ]
                    [ <a href="${pageContext.request.contextPath}/camiones?op=formBaja&id=${c.id}">eliminar</a> ]
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>

<p><a href="${pageContext.request.contextPath}/admin?op=home">Volver</a></p>
</body></html>


