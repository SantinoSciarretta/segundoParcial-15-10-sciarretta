<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 14/10/2025
  Time: 20:20
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<html>
<head><title>Cancelar Viaje</title></head>
<body>
<h1>Cancelar Viaje</h1>

<p>
  ¿Confirmás cancelar el viaje <strong>id=${viaje.id}</strong>?
  <br/>
  Chofer: ${viaje.chofer.apellido}, ${viaje.chofer.nombre} (DNI: ${viaje.chofer.dni})<br/>
  Camión: ${viaje.camion.dominio} - ${viaje.camion.marca} ${viaje.camion.modelo}<br/>
  Recorrido: ${viaje.recorrido.origen.nombre} → ${viaje.recorrido.destino.nombre}<br/>
  Estado: ${viaje.estado}
</p>

<form method="post" action="${pageContext.request.contextPath}/viajes">
  <input type="hidden" name="op" value="cancelar">
  <input type="hidden" name="id" value="${viaje.id}">
  <button type="submit">Sí, cancelar</button>
  <a href="${pageContext.request.contextPath}/viajes?op=listar">Volver</a>
</form>

</body>
</html>

