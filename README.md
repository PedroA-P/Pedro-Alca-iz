# Proyecto Java Maven - Order Management

Este proyecto es una aplicación Java desarrollada con Maven y Java Swing para la gestión de pedidos.

La aplicación permite consultar pedidos existentes, crear nuevos pedidos, eliminar pedidos y visualizar sus importes en euros y dólares.

## Tabla de Contenidos

- [Introducción](#introducción)
- [Requisitos](#requisitos)
- [Configuración del Entorno](#configuración-del-entorno)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Compilación y Ejecución](#compilación-y-ejecución)
- [Uso de la Aplicación](#uso-de-la-aplicación)
- [Persistencia de Datos](#persistencia-de-datos)
- [Tipo de Cambio EUR/USD](#tipo-de-cambio-eurusd)
- [Contribución](#contribución)
- [Licencia](#licencia)

---

## Introducción

Este proyecto ha sido desarrollado para aprender y aplicar conceptos relacionados con Java, Maven y el desarrollo de interfaces gráficas mediante Java Swing.

La aplicación utiliza una arquitectura basada en MVC, separando la vista, el controlador y los modelos de datos.

También se utiliza Jackson para trabajar con archivos JSON y un servicio externo para obtener el tipo de cambio entre euros y dólares.

## Requisitos

Antes de comenzar, asegúrate de tener instalado lo siguiente en tu sistema:

- **Java 17 (JDK)**
- **Maven**
- **Visual Studio Code** o cualquier IDE compatible con Java.
- Conexión a Internet para obtener el tipo de cambio EUR/USD.

Puedes comprobar que Java está correctamente instalado con:

```bash
java -version
```

Y comprobar Maven con:

```bash
mvn -version
```

## Configuración del Entorno

### 1. Instalar Java

La aplicación utiliza Java 17.

Puedes comprobar la versión instalada mediante:

```bash
java -version
```

### 2. Instalar Maven

Maven se utiliza para gestionar las dependencias y compilar el proyecto.

Puedes comprobar que está correctamente instalado ejecutando:

```bash
mvn -version
```

### 3. Configurar el IDE

Para trabajar con este proyecto se puede utilizar Visual Studio Code, IntelliJ IDEA, Eclipse u otro IDE compatible con Java.

Si utilizas Visual Studio Code, se recomienda instalar:

- Java Extension Pack
- Maven for Java

## Estructura del Proyecto

La estructura principal del proyecto es la siguiente:

```plaintext
demo/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── introsoftware/
│   │   │           ├── Main.java
│   │   │           ├── Calculator.java
│   │   │           ├── controller/
│   │   │           │   └── OrderController.java
│   │   │           ├── model/
│   │   │           │   ├── Article.java
│   │   │           │   └── Order.java
│   │   │           ├── service/
│   │   │           │   └── ExchangeRateService.java
│   │   │           └── view/
│   │   │               └── OrderView.java
│   │   └── resources/
│   │       ├── orders.json
│   │       └── app.png
│   └── test/
├── pom.xml
├── README.md
└── target/
```

## Compilación y Ejecución

Para compilar el proyecto, abre una terminal en la carpeta raíz, donde se encuentra el archivo `pom.xml`.

Ejecuta:

```bash
mvn clean package
```

Si la compilación se realiza correctamente, Maven mostrará:

```text
BUILD SUCCESS
```

El archivo `.jar` generado se encontrará dentro de la carpeta:

```text
target/
```

La aplicación también puede ejecutarse desde el IDE ejecutando la clase:

```text
Main.java
```

## Uso de la Aplicación

Al iniciar la aplicación aparece una interfaz gráfica desde la que se pueden gestionar los pedidos.

### Visualizar los pedidos disponibles

Al abrir la aplicación se muestra una lista con los identificadores de los pedidos existentes.

Por ejemplo:

```text
O001
O002
O003
O004
O005
```

Al seleccionar uno de estos identificadores, se introduce automáticamente en el campo `Order ID`.

### Buscar un pedido

Para consultar un pedido:

1. Selecciona un ID de la lista o escribe el identificador en el campo `Order ID`.
2. Pulsa el botón `Search`.
3. La aplicación mostrará la información correspondiente al pedido.

Para cada artículo se muestra:

- Nombre.
- Cantidad.
- Precio unitario.
- Descuento.
- Importe final después del descuento.

También se muestran los totales del pedido.

### Crear un pedido

Para crear un nuevo pedido:

1. Pulsa el botón `Create Order`.
2. Introduce un nuevo identificador para el pedido.
3. Introduce los datos del artículo:
   - Nombre.
   - Cantidad.
   - Precio unitario.
   - Descuento.
4. La aplicación permite añadir varios artículos al mismo pedido.
5. Cuando finalice la creación, el pedido se guarda automáticamente.

El identificador del pedido debe ser único.

Si se intenta utilizar un identificador que ya existe, la aplicación mostrará un mensaje de error y no creará el pedido.

### Eliminar un pedido

Para eliminar un pedido:

1. Selecciona el identificador del pedido o escríbelo en el campo `Order ID`.
2. Pulsa el botón `Delete Order`.
3. Confirma la eliminación.

Después de eliminarlo:

- El pedido desaparece de la lista de pedidos disponibles.
- El archivo de pedidos se actualiza.
- El cambio se mantiene después de cerrar y volver a abrir la aplicación.

## Persistencia de Datos

Los pedidos se almacenan mediante un archivo:

```text
orders.json
```

El proyecto incluye un archivo inicial dentro de:

```text
src/main/resources/orders.json
```

Cuando se inicia la aplicación por primera vez, este archivo se utiliza para crear el archivo de trabajo `orders.json`.

La aplicación utiliza este archivo externo para permitir su modificación.

Cuando se crea o elimina un pedido, `orders.json` se actualiza automáticamente.

De esta forma, los cambios realizados por el usuario se conservan después de cerrar y volver a ejecutar la aplicación.

## Tipo de Cambio EUR/USD

La aplicación muestra los importes de los pedidos tanto en euros como en dólares.

Se muestran:

- Total bruto en EUR.
- Total con descuentos en EUR.
- Total bruto en USD.
- Total con descuentos en USD.

El tipo de cambio EUR/USD no se almacena como una constante fija.

La aplicación consulta el tipo de cambio mediante un servicio externo utilizando la clase:

```text
ExchangeRateService.java
```

Para realizar la petición HTTP se utiliza `HttpClient` de Java y Jackson para procesar la respuesta JSON.

## Tecnologías Utilizadas

El proyecto utiliza las siguientes tecnologías:

- Java 17
- Java Swing
- Maven
- Jackson
- SLF4J
- Logback
- Java HttpClient
- JSON
- Git
- GitHub
- GitHub Actions

## Contribución

Si deseas contribuir a este proyecto, puedes seguir estos pasos:

1. Haz un fork del repositorio.
2. Crea una nueva rama:

```bash
git checkout -b feature-nueva-funcionalidad
```

3. Realiza los cambios necesarios.
4. Haz un commit:

```bash
git commit -am "Agregué nueva funcionalidad"
```

5. Sube los cambios al repositorio:

```bash
git push origin feature-nueva-funcionalidad
```

6. Crea un pull request.

## Licencia

Este proyecto está bajo la Licencia MIT. Consulta el archivo `LICENSE` para más detalles.