// Script para mostrar/ocultar la contraseña y avisar si está activado Bloq Mayús
(function () {
    // Obtiene los elementos del formulario
    const pass = document.getElementById('password');
    const btn  = document.getElementById('btn-toggle-pass');
    const caps = document.getElementById('caps-hint');
    // Si falta alguno, no hace nada
    if (!pass || !btn) return;

    // Cambia el tipo del input entre 'password' y 'text' al hacer clic
    btn.addEventListener('click', () => {
        pass.type = (pass.type === 'password') ? 'text' : 'password';
        btn.textContent = (pass.type === 'password') ? 'Mostrar Password' : 'Ocultar Password';
    });

    // Función para mostrar el aviso si Bloq Mayús está activado
    const toggleCaps = (e) => {
        if (!caps || !e.getModifierState) return;
        caps.style.display = e.getModifierState('CapsLock') ? 'inline' : 'none';
    };
    // Detecta Bloq Mayús mientras el usuario escribe
    pass.addEventListener('keydown', toggleCaps);
    pass.addEventListener('keyup', toggleCaps);
})();
