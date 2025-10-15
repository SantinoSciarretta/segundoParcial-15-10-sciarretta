<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 15:47
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>Modificar Camión</title></head>
<body>
<h1>Modificar Camión</h1>

<c:if test="${param.err == '1'}">
    <p style="color:red">No se pudo guardar el camión. Revisá los datos.</p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/camiones">
    <input type="hidden" name="op" value="modificar">
    <input type="hidden" name="id" value="${camion.id}">

    <p><strong>Dominio:</strong> ${camion.dominio}</p>

    <label>Marca:</label>
    <input type="text" name="marca" required value="${camion.marca}"><br><br>

    <label>Modelo:</label>
    <input type="text" name="modelo" required value="${camion.modelo}"><br><br>

    <label>Toneladas máx.:</label>
    <input type="number" step="0.1" min="0" name="toneladasmax" required value="${camion.toneladasmax}"><br><br>

    <label>Tanque (litros):</label>
    <input type="number" step="0.1" min="0" name="tanqueLitros" required value="${camion.tanqueLitros}"><br><br>

    <label>Consumo (litros x km):</label>
    <input type="number" step="0.001" min="0" name="consumoLitrosPorKm" required value="${camion.consumoLitrosPorKm}"><br><br>

    <label>Estado:</label>
    <select name="estado" required>
        <c:forEach var="e" items="${estados}">
            <option value="${e}" <c:if test="${camion.estado == e}">selected</c:if>>${e}</option>
        </c:forEach>
    </select>
    <br><br>

    <button type="submit">Guardar Modificación</button>
    <a href="${pageContext.request.contextPath}/camiones?op=listar">Cancelar</a>
</form>
</body></html>



