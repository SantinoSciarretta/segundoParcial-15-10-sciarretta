<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 15:48
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<html>
<head>
  <title>Modificar Chofer</title>
</head>
<body>
<h1>Modificar Chofer</h1>

<c:if test="${param.err == '1'}">
  <p style="color:red">No se pudo guardar el chofer. Revisá los datos.</p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/choferes">
  <input type="hidden" name="op" value="modificar">
  <input type="hidden" name="id" value="${chofer.id}">

  <label>DNI:</label>
  <input type="text" name="dni" required value="${chofer.dni}">
  <br><br>

  <label>Nombre:</label>
  <input type="text" name="nombre" required value="${chofer.nombre}">
  <br><br>

  <label>Apellido:</label>
  <input type="text" name="apellido" value="${chofer.apellido}">
  <br><br>

  <label>Telefono:</label>
  <input type="text" name="telefono" value="${chofer.telefono}">
  <br><br>

  <label>Categoria (ID):</label>
  <input type="number" name="categoriaId" value="${chofer.categoria.id}">
  <br><br>

  <button type="submit">Guardar Modificacion</button>
  <a href="${pageContext.request.contextPath}/choferes?op=listar">Cancelar</a>
</form>
</body>
</html>

