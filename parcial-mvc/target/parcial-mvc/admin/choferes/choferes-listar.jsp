<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 16:11
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>Choferes</title></head><body>
<h1>Choferes</h1>

<p>
    <a href="${pageContext.request.contextPath}/choferes?op=nuevo">+ Agregar chofer</a>
</p>

<c:if test="${not empty error}">
    <p style="color:red"><c:out value="${error}"/></p>
</c:if>

<c:choose>
    <c:when test="${empty choferes}">
        <p><c:out value="${empty param.dni ? 'No hay choferes cargados.' : 'No encontramos chofer con ese DNI.'}"/></p>
    </c:when>
    <c:otherwise>
        <ul>
            <c:forEach var="c" items="${choferes}">
                <li>
                    id=${c.id} | dni=${c.dni} | nombre=${c.nombre} ${c.apellido} | tel=${c.telefono}
                    [ <a href="${pageContext.request.contextPath}/choferes?op=formModificar&id=${c.id}">modificar</a> ]
                    [ <a href="${pageContext.request.contextPath}/choferes?op=formBaja&id=${c.id}">eliminar</a> ]
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>

<p><a href="${pageContext.request.contextPath}/admin?op=home">Volver</a></p>
</body></html>

