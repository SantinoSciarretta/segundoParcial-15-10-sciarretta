<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 15:48
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<html><head><title>Baja de Chofer</title></head><body>
<h1>Eliminar Chofer</h1>
<p>¿Confirmás eliminar el chofer <strong>${chofer.nombre} ${chofer.apellido}</strong> (id=${chofer.id})?</p>

<form method="post" action="${pageContext.request.contextPath}/choferes">
    <input type="hidden" name="op" value="eliminar">
    <input type="hidden" name="id" value="${chofer.id}">
    <button type="submit">Sí, eliminar</button>
    <a href="${pageContext.request.contextPath}/choferes?op=listar">Cancelar</a>
</form>
</body></html>

