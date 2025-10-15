<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 15:47
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<html>
<head><title>Baja de Camión</title></head>
<body>
<h1>Eliminar Camión</h1>
<c:if test="${param.ok == '1'}">
    <p style="color:green">Operación realizada con éxito.</p>
</c:if>
<c:if test="${param.err == '1'}">
    <p style="color:red">No se pudo completar la operación.</p>
</c:if>
<p>¿Confirmás eliminar el camión <strong>${camion.marca} ${camion.modelo}</strong>
    (id=${camion.id}, dominio=${camion.dominio})?</p>

<form method="post" action="${pageContext.request.contextPath}/camiones">
    <input type="hidden" name="op" value="eliminar">
    <input type="hidden" name="id" value="${camion.id}">
    <button type="submit">Sí, eliminar</button>
    <a href="${pageContext.request.contextPath}/camiones?op=listar">Cancelar</a>
</form>
</body>
</html>

