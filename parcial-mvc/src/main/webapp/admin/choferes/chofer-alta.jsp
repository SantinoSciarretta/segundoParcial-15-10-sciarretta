<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 15:48
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html; charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head>
  <title>Alta Chofer</title>
</head>
<body>
<h1>Alta de Chofer</h1>

<c:if test="${param.err == '1'}">
  <p style="color:red">No se pudo guardar el chofer. Revisá los datos.</p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/choferes">
  <input type="hidden" name="op" value="alta">

  <label>DNI:</label>
  <input type="text" name="dni" required>
  <br><br>

  <label>Nombre:</label>
  <input type="text" name="nombre" required>
  <br><br>

  <label>Apellido:</label>
  <input type="text" name="apellido" required>
  <br><br>

  <label>Telefono:</label>
  <input type="text" name="telefono" required>
  <br><br>

  <label>Usuario:</label>
  <input type="text" name="username" required>
  <br><br>

  <label>Password:</label>
  <input type="password" name="password" required>
  <br><br>

  <label>Categoria (ID):</label>
  <input type="number" name="categoriaId">
  <br><br>

  <button type="submit">Crear</button>
  <a href="${pageContext.request.contextPath}/choferes?op=listar">Cancelar</a>
</form>
</body>
</html>

