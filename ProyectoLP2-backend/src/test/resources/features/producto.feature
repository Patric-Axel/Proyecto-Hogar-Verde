# language: es
Característica: Gestión de productos
  Escenario: Crear un producto con catálogos válidos
    Dado que la categoría, proveedor y estado existen
    Cuando el administrador crea un producto con espacios alrededor de sus textos
    Entonces se guarda con los textos normalizados

  Escenario: Rechazar un producto cuya categoría no existe
    Dado que la categoría indicada no existe
    Cuando el administrador intenta crear el producto
    Entonces se informa que la categoría no fue encontrada
    Y el producto no se guarda
