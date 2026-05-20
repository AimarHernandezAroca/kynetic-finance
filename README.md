# 💰 Kynetic Finance

Aplicación de escritorio para Windows desarrollada en Java (Swing) que permite gestionar las finanzas personales de forma visual e intuitiva, con soporte multiusuario, exportación a PDF y Excel, y estadísticas detalladas.

## ✨ Funcionalidades

- 🔐 Sistema de login y registro de usuarios con contraseña cifrada
- 💸 Registro de ingresos y gastos con categorías y fechas
- 📊 Panel de estadísticas con gráficas por categoría y mes
- 📄 Exportación de informes en PDF con diseño profesional
- 📁 Exportación a Excel (CSV)
- 🔍 Filtros por mes, año y búsqueda por texto
- ⏱️ Cierre automático de sesión por inactividad
- 🌙 Diseño dark mode premium

## 🛠️ Tecnologías

- **Java 11+**
- **Swing** — interfaz gráfica de escritorio
- **OpenPDF 1.3.30** — generación de informes PDF
- **NetBeans** — entorno de desarrollo

## 📁 Estructura del proyecto

```
Kynetic Finance/
├── src/
│   ├── modelo/
│   │   ├── Movimiento.java       # Modelo de datos
│   │   └── GestorDatos.java      # Lógica de negocio y persistencia
│   ├── vista/
│   │   ├── VentanaPrincipal.java # Ventana principal
│   │   ├── VentanaLogin.java     # Login de usuarios
│   │   ├── VentanaRegistro.java  # Registro de nuevos usuarios
│   │   ├── PanelEstadisticas.java# Gráficas y estadísticas
│   │   └── SplashScreen.java     # Pantalla de bienvenida
│   └── seguridad/
│       └── PasswordUtils.java    # Cifrado de contraseñas
├── dist/
│   └── lib/
│       └── openpdf-1.3.30.jar    # Librería PDF
└── src/recursos/
    └── logo.png
```

## 🚀 Instalación y uso

### Requisitos
- Java 11 o superior instalado

### Ejecutar desde NetBeans
1. Clona el repositorio
```bash
git clone https://github.com/AimarHernandezAroca/kynetic-finance.git
```
2. Abre el proyecto en **NetBeans**
3. Añade `openpdf-1.3.30.jar` como librería en **Properties → Libraries**
4. Ejecuta con **F6**

## 👨‍💻 Autor

**Aimar Hernandez** — [@AimarHernandezAroca](https://github.com/AimarHernandezAroca)