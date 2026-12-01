<div align="center">
# 🎮 GPUHUB
 
**Plataforma web para la búsqueda de tarjetas gráficas y la gestión de inventario de tiendas tecnológicas**
 
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=for-the-badge&logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=for-the-badge&logo=css3&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)
 
</div>
---
 
## 📖 Descripción
 
Encontrar una tarjeta gráfica (GPU) disponible implica visitar muchas tiendas, comparar precios y revisar especificaciones dispersas. **GPUHUB** centraliza esa información: los clientes buscan una GPU y ven **qué tiendas la tienen disponible**, mientras que las tiendas gestionan su inventario, almacenes y trabajadores desde un panel de control.
 
Proyecto desarrollado para el curso **Desarrollo Web Integrado** — Universidad Tecnológica del Perú (UTP), 2025.
 
## ✨ Funcionalidades
 
- 🔍 **Buscador público de GPUs** (no requiere registro) que muestra las tiendas donde hay disponibilidad.
- 🏪 **Registro e inicio de sesión de tiendas** con validación de formato en los campos.
- 👷 **CRUD de trabajadores**: registrar, editar y deshabilitar.
- 🏬 **CRUD de almacenes** de cada tienda (varias sedes con una sola cuenta).
- 📦 **CRUD de productos (GPUs)**: marca ensambladora, marca de tarjeta, modelo, serie, descripción, especificaciones técnicas, componentes compatibles, imagen y estado de stock.
- 🕓 **Historial de cambios**: trazabilidad de qué trabajador modificó qué y cuándo.
- 🌙 Modo oscuro/claro y diseño con estilo retro-gamer.
- ♻️ Vistas reutilizables con **Thymeleaf Fragments** (cabecera, pie de página, etc.).
## 🛠️ Tecnologías
 
| Capa | Tecnología |
|------|-----------|
| Backend | Java, Spring Boot, Spring MVC, Spring Security |
| Persistencia | Spring Data JPA, Hibernate |
| Base de datos | MySQL |
| Frontend | Thymeleaf, HTML5, CSS3, JavaScript |
| Control de versiones | Git y GitHub |
 
## 🗄️ Base de datos
 
Tablas principales: `tiendas`, `usuarios`, `trabajadores`, `almacen`, `producto`, `datos` y `cambios`.
 
```
tiendas 1───N almacen 1───N producto 1───N datos
tiendas 1───N usuarios
tiendas 1───N trabajadores
cambios N───1 almacen | cambios N───1 producto | cambios N───1 trabajadores
```
 
> Puedes agregar aquí la imagen del diagrama E-R: `![Diagrama E-R](docs/diagrama-er.png)`
 
## 📁 Estructura del proyecto
 
```
GPUHUB
├── src/main/java/com/GPUHUB/GPUHUB
│   ├── controlador/      # Controladores (MVC)
│   ├── modelo/           # Entidades JPA
│   ├── servicio/         # Lógica de negocio
│   └── GpuhubApplication.java
└── src/main/resources
    ├── static/           # css/ y js/
    ├── templates/        # Vistas Thymeleaf (index, buscar, login, registro, panel, gestion, inventario)
    └── application.properties
```
 
## 🚀 Instalación y ejecución
 
### Requisitos
- Java JDK 17 o superior (ajusta según tu proyecto)
- Maven
- MySQL
### Pasos
 
1. **Clonar el repositorio**
```bash
git clone https://github.com/Sebas-out/GPUHUB.git
cd GPUHUB
```
 
2. **Crear la base de datos en MySQL**
```sql
CREATE DATABASE gpuhub;
```
 
3. **Configurar `src/main/resources/application.properties`**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gpuhub
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_CONTRASEÑA
spring.jpa.hibernate.ddl-auto=update
```
 
4. **Ejecutar la aplicación**
```bash
mvn spring-boot:run
```
 
5. Abrir en el navegador: **http://localhost:8080**
## 📸 Capturas
 
| Inicio | Buscador |
|:---:|:---:|
| ![Inicio](docs/screenshots/inicio.png) | ![Buscador](docs/screenshots/buscar.png) |
 
| Login | Registro |
|:---:|:---:|
| ![Login](docs/screenshots/login.png) | ![Registro](docs/screenshots/registro.png) |
 
| Panel de control | Inventario |
|:---:|:---:|
| ![Panel](docs/screenshots/panel.png) | ![Inventario](docs/screenshots/inventario.png) |
 
| Gestión de trabajadores | Historial de cambios |
|:---:|:---:|
| ![Trabajadores](docs/screenshots/trabajadores.png) | ![Cambios](docs/screenshots/cambios.png) |
 
## 🔮 Mejoras futuras
 
- API REST para mayor escalabilidad e interoperabilidad.
- Recomendaciones inteligentes según preferencias del usuario.
- Verificación automática de compatibilidad con otros componentes del PC.
- Modo para daltonismo (cambio de paleta de colores).
## 👥 Autores
 
- Quispe Sayas, Sebastian Antonio
- Huanca Arellano, Cristian Gianfranco
- Ortega Fernandez, Cristian Oscar
**Profesor:** Flores Rujel, Carlos Ignacio
 
---
 
<div align="center">Hecho con ☕ y Spring Boot · UTP 2025</div>
 
