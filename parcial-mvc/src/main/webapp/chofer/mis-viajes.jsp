<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 00:21
  To change this template use File | Settings | File Templates.
--%>

<%--
  Muestra todos los viajes asignados al chofer que inició sesión.
  Desde aca el chofer puede ver el estado de cada viaje y realizar acciones según corresponda.
  Si no hay viajes asignados, muestra un mensaje.
--%>

<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head><title>Mis viajes</title></head>
<body>
<h1>Mis viajes</h1>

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
        <p>No tenés viajes asignados.</p>
    </c:when>
    <c:otherwise>
        <ul>
            <c:forEach var="v" items="${viajes}">
                <li>
                    id=${v.id}
                    | Recorrido: ${v.recorrido.origen.nombre} → ${v.recorrido.destino.nombre}
                    | Camión: ${v.camion.dominio} (${v.camion.marca} ${v.camion.modelo})
                    | Estado: ${v.estado}
                    | km=${v.kmEstimados} | días=${v.diasEstimados} | tanques=${v.tanquesEstimados}

                    <!-- Acciones según estado -->
                    <c:choose>
                        <c:when test="${v.estado.name() == 'PENDIENTE'}">
                            <form style="display:inline" method="post" action="${pageContext.request.contextPath}/mis-viajes">
                                <input type="hidden" name="op" value="iniciar">
                                <input type="hidden" name="id" value="${v.id}">
                                <button type="submit">Iniciar</button>
                            </form>
                        </c:when>

                        <c:when test="${v.estado.name() == 'EN_CURSO'}">
                            <form style="display:inline" method="post" action="${pageContext.request.contextPath}/mis-viajes">
                                <input type="hidden" name="op" value="finalizar">
                                <input type="hidden" name="id" value="${v.id}">
                                <button type="submit">Finalizar</button>
                            </form>
                        </c:when>

                        <c:otherwise>
                        </c:otherwise>
                    </c:choose>
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>

<p><a href="${pageContext.request.contextPath}/logout">Salir</a></p>
</body>
</html>

