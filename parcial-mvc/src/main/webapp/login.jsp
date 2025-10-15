<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 13/10/2025
  Time: 21:54
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login</title>
    <script defer src="${pageContext.request.contextPath}/js/funciones.js"></script>
</head>
<body>
<h2>Iniciar sesión</h2>

<form method="post" action="${pageContext.request.contextPath}/login">
    <div>
        <label>Usuario:</label>
        <input type="text" name="username" value="${rememberUsername}" required>
    </div>

    <div>
        <label>Contraseña:</label>
        <input type="password" id="password" name="password" required />
        <button type="button" id="btn-toggle-pass">Mostrar Password</button>
        <small id="caps-hint" style="color:orange;display:none;">
            Bloq Mayus activado
        </small>
    </div>


    <div>
        <label>
            <input type="checkbox" name="remember"
                   <c:if test="${not empty rememberUsername}">checked</c:if> />
            Recordarme
        </label>
    </div>

    <div>
        <button type="submit">Ingresar</button>
    </div>
</form>
</body>
</html>






