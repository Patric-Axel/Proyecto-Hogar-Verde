# language: es
Característica: Gestión de usuarios
  Escenario: Registrar un cliente con correo normalizado
    Dado que el correo no está registrado
    Cuando se registra un cliente con correo en mayúsculas y espacios
    Entonces el correo queda normalizado y la contraseña codificada

  Escenario: Rechazar el registro de un correo existente
    Dado que el correo ya pertenece a un usuario
    Cuando se intenta registrar un cliente con ese correo
    Entonces se informa que el correo ya está registrado
    Y no se guarda otro usuario
