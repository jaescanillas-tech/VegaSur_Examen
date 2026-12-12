Caso Nº 1
SUPERMERCADO VEGA SUR

Contexto
El supermercado Vega Sur lleva 20 años atendiendo a los vecinos de un barrio de Santiago. Es un negocio familiar que se hizo conocido por la atención cercana: muchos clientes compran casi todos los días y conocen a los cajeros por su nombre.
La tienda vende dos grandes grupos de productos. Los perecibles son alimentos frescos, como lácteos, carnes y congelados, que necesitan frío y tienen una vida útil corta. Los no perecibles son abarrotes, como arroz, aceite, conservas y productos de limpieza, que se mantienen por mucho más tiempo.
El equipo está formado por un administrador, cuatro cajeros y dos reponedores que trabajan en la tienda, además de un encargado de bodega. El administrador revisa las ventas y decide qué pedir a cada proveedor.
Modelo de negocio
Los productos llegan desde proveedores de distintas ciudades, como Santiago, Valparaíso y Concepción. Cuando llega una entrega, el encargado de bodega la anota en un cuaderno y la lleva a góndola. Cada proveedor entrega varios productos distintos, por lo que su nombre aparece en muchas líneas del cuaderno.
El precio final se calcula a mano en caja, sumando el IVA o el recargo que corresponda a cada producto. Cuando un producto se agota, el reponedor avisa de palabra al administrador, y a veces el aviso llega tarde.
Problema
Los precios se cobran mal porque cada producto se calcula distinto y no hay una lista única. En hora punta, un cajero puede cobrar un precio antiguo y el cliente lo nota recién en la casa.
Los productos vencidos o agotados no se detectan a tiempo, porque nadie revisa las fechas de todos los perecibles a la vez. El cuaderno se pierde o se ensucia con el agua del congelador, y nadie sabe con claridad cuántos productos tiene cada proveedor ni cuánto vale el inventario completo.
Solución
Una aplicación de escritorio que registre cada producto con un código único, lo asocie a su proveedor, lleve su estado (en bodega, en góndola o agotado) y calcule su precio final. El administrador verá todo el inventario en una sola tabla.
Objetivos de la aplicación
•	Registrar productos perecibles y no perecibles.
•	Asociar cada producto a un proveedor.
•	Controlar el estado de cada producto.
•	Calcular el precio final de forma automática.
•	Guardar todo en una base de datos (MySQL u Oracle), para que no se pierda al cerrar la aplicación.
Requisitos del modelo (orientación a objetos)
•	Producto es una clase abstracta, con los datos comunes: nombre, marca y precio base.
•	Hay dos tipos de producto: Perecible y NoPerecible. Cada uno tiene dos datos propios, con rango o lista de opciones.
•	Cada tipo calcula su precio final con su propia regla (recargo por frío en Perecible, IVA en NoPerecible).
•	La interfaz Etiquetable define el contrato común: generar la etiqueta de precio.
•	Cada producto se asocia a un proveedor. Un proveedor puede tener varios productos.
•	Cada producto tiene un código con formato LLL999. No se repite y no se puede modificar.
•	Estados en orden: En bodega, En góndola y Agotado. Todo producto se registra en el primero.
Requisitos funcionales
•	RF1. Registrar un producto desde un formulario en una ventana secundaria, asociado a un proveedor ya registrado o a uno nuevo que se crea en ese momento.
•	RF2. Mostrar en la ventana principal una tabla con todos los productos: código, tipo, proveedor, estado y precio final.
•	RF3. Buscar productos en tiempo real por código o por nombre del proveedor.
•	RF4. Editar el producto seleccionado. El formulario se abre con sus datos cargados, el código no es editable y la tabla muestra los cambios al guardar.
•	RF5. Eliminar el producto seleccionado, previa confirmación del usuario.
•	RF6. Al elegir el tipo en el formulario, solo quedan habilitados los datos propios de ese tipo.
•	RF7. Todas las ventanas usan una hoja de estilos propia de la aplicación.
•	RF8. Toda la información se guarda en MySQL u Oracle. Al cerrar y volver a abrir la aplicación, los datos siguen ahí.
Requisitos no funcionales (técnicos)
•	Interfaz gráfica de escritorio con JavaFX, con vistas diseñadas en FXML.
•	Entorno de desarrollo: IntelliJ IDEA. Las dependencias se declaran con Maven (pom.xml) y las vistas FXML se diseñan con Scene Builder.
•	Arquitectura MVC: la vista muestra los datos, el controlador responde a los eventos y valida, y el modelo guarda las reglas del negocio. Cada capa tiene su responsabilidad.
•	Acceso a datos con el patrón DAO/Repository: una interfaz define las operaciones, una clase concreta se conecta a la base de datos y un Repository centraliza todo. El controlador solo habla con el Repository.
•	Todas las consultas SQL usan sentencias parametrizadas. No se pegan valores directamente en el texto de la consulta.
•	Validaciones: ningún dato obligatorio queda vacío, los números tienen rango, las opciones vienen de una lista cerrada y el mensaje de error indica qué corregir.
•	El proyecto se gestiona con control de versiones, y ambos integrantes hacen sus propios cambios en el historial.
Reglas del negocio
•	Un proveedor puede tener hasta 4 productos.
•	Puede haber hasta 30 perecibles y 50 no perecibles, sin contar los agotados.
•	Las reglas adicionales de la variante (regla R e interfaz I) las asigna el docente.
Glosario simple
•	JavaFX: biblioteca de Java para crear ventanas de escritorio.
•	MVC: forma de separar la aplicación en vista (lo que se ve), controlador (lo que responde) y modelo (las reglas).
•	DAO: clase que sabe cómo leer y guardar datos en la base de datos.
•	Repository: capa que reúne las operaciones de datos para que el controlador no toque la base directamente.
•	Interfaz (contrato): lista de cosas que deben saber hacer varias clases, aunque cada una lo haga a su manera.


REGLAS ADICIONALES
Reglas de negocio adicionales:
•	R3. Capacidad por tipo: cada tipo admite como máximo la cantidad de elementos indicada en la ficha, sin contar los que están en el último estado. Un registro que supere esa capacidad se rechaza con un mensaje que indica el motivo.
Requisitos de interfaz adicionales:
•	I1. Tema acorde al contexto: deben integrar un diseño simple con colores y tonalidades acorde al contexto desarrollado.

Modificaciones:

Se modifica el proyecto abarcando el total problema del cliente, entregando algo mas completo, se cambio el modelo codigo por AAABBB123, se integro modelo mejorable y extendible.
