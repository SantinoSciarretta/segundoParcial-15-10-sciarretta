<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 20:21
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head><title>Viajes</title></head>
<body>
<h1>Viajes</h1>

<p><a href="${pageContext.request.contextPath}/viajes?op=nuevo">+ Crear viaje</a></p>

<c:if test="${param.ok == '1'}">
  <p style="color:green">Operación realizada con éxito.</p>
</c:if>
<c:if test="${param.err == '1'}">
  <p style="color:red">No se pudo completar la operación.</p>
</c:if>
<c:if test="${not empty error}">
  <p style="color:red"><c:out value="${error}"/></p>
</c:if>

<c:choose>
  <c:when test="${empty viajes}">
    <p>No hay viajes.</p>
  </c:when>
  <c:otherwise>
    <ul>
      <c:forEach var="v" items="${viajes}">
        <li>
          id=${v.id} | Chofer=${v.chofer.apellido}, ${v.chofer.nombre} (DNI: ${v.chofer.dni})
          | Camión=${v.camion.dominio}
          | Recorrido=${v.recorrido.origen.nombre} → ${v.recorrido.destino.nombre}
          | Estado=${v.estado}
          | km=${v.kmEstimados} | días=${v.diasEstimados} | tanques=${v.tanquesEstimados}
          [ <a href="${pageContext.request.contextPath}/viajes?op=formBaja&id=${v.id}">cancelar</a> ]
        </li>
      </c:forEach>
    </ul>
  </c:otherwise>
</c:choose>

<p><a href="${pageContext.request.contextPath}/admin?op=home">Volver</a></p>
</body>
</html>

