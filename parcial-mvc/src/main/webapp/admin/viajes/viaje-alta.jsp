<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 20:20
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head><title>Alta de Viaje</title></head>
<body>
<h1>Alta de Viaje</h1>

<c:if test="${param.err == 'chofer'}">
  <p style="color:red">No existe un chofer con ese DNI.</p>
</c:if>
<c:if test="${param.err == 'alta'}">
  <p style="color:red">No se pudo crear el viaje. Revisá los datos.</p>
</c:if>

<!-- Buscar chofer por DNI -->
<form method="post" action="${pageContext.request.contextPath}/viajes">
  <input type="hidden" name="op" value="buscarChofer">
  <label>DNI del chofer:</label>
  <input type="text" name="dni" required value="${dniChofer}">
  <button type="submit">Buscar</button>
</form>

<hr/>

<!-- Si ya se buscó y hay combos cargados -->
<c:if test="${not empty camiones && not empty ciudades && not empty dniChofer}">
  <form method="post" action="${pageContext.request.contextPath}/viajes">
    <input type="hidden" name="op" value="alta">
    <input type="hidden" name="dniChofer" value="${dniChofer}">

    <p><strong>Chofer DNI:</strong> ${dniChofer}</p>

    <label>Camión disponible:</label>
    <select name="camionId" required>
      <c:forEach var="ca" items="${camiones}">
        <option value="${ca.id}">${ca.dominio} - ${ca.marca} ${ca.modelo} (ton=${ca.toneladasmax})</option>
      </c:forEach>
    </select>
    <br/><br/>

    <label>Origen:</label>
    <select name="origenId" required>
      <c:forEach var="ci" items="${ciudades}">
        <option value="${ci.id}">${ci.nombre}</option>
      </c:forEach>
    </select>
    <br/><br/>

    <label>Destino:</label>
    <select name="destinoId" required>
      <c:forEach var="ci" items="${ciudades}">
        <option value="${ci.id}">${ci.nombre}</option>
      </c:forEach>
    </select>
    <br/><br/>

    <button type="submit">Crear viaje pendiente</button>
    <a href="${pageContext.request.contextPath}/viajes?op=listar">Cancelar</a>
  </form>
</c:if>

<p><a href="${pageContext.request.contextPath}/viajes?op=listar">Volver</a></p>
</body>
</html>

