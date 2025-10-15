<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 15:47
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html; charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head><title>Alta Camión</title></head>
<body>
<h1>Alta de Camión</h1>

<c:if test="${param.err == '1'}">
  <p style="color:red">No se pudo guardar el camión. Revisá los datos.</p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/camiones">
  <input type="hidden" name="op" value="alta">

  <label>Dominio:</label>
  <input type="text" name="dominio" required>
  <br><br>

  <label>Marca:</label>
  <input type="text" name="marca" required>
  <br><br>

  <label>Modelo:</label>
  <input type="text" name="modelo" required>
  <br><br>

  <label>Toneladas máx.:</label>
  <input type="number" step="0.1" min="0" name="toneladasmax" required>
  <br><br>

  <label>Tanque (litros):</label>
  <input type="number" step="0.1" min="0" name="tanqueLitros" required>
  <br><br>

  <label>Consumo (litros x km):</label>
  <input type="number" step="0.001" min="0" name="consumoLitrosPorKm" required>
  <br><br>

  <label>Estado (enum):</label>
  <input type="text" name="estado" placeholder="EJ: DISPONIBLE" required>
  <br><br>

  <button type="submit">Crear</button>
  <a href="${pageContext.request.contextPath}/camiones?op=listar">Cancelar</a>
</form>
</body>
</html>

