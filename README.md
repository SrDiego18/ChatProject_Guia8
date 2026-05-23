# Chat con Sockets Java — Guia 8 Taller de Programacion

## Estructura del Proyecto

```
ChatProject/
├── ServidorChat/
│   └── src/
│       ├── servidor/
│       │   └── ServidorChat.java       ← Clase principal (main)
│       ├── modelo/
│       │   └── ClienteConectado.java   ← Hilo por cliente
│       └── util/
│           └── Logger.java             ← Utilidad de logs
└── ClienteChat/
    └── src/
        ├── cliente/
        │   ├── ClienteChat.java        ← Clase principal (main)
        │   └── GestorConexion.java     ← Logica de red
        ├── gui/
        │   ├── VentanaConexion.java    ← Pantalla de conexion (Swing)
        │   └── VentanaChat.java        ← Pantalla del chat (Swing)
        └── util/
            └── ClienteLogger.java      ← Utilidad de logs
```

---

## Instrucciones de Ejecucion en NetBeans

### Proyecto ServidorChat

1. Abrir NetBeans → File → New Project → Java → Java Application
2. Nombre: `ServidorChat`
3. Deshabilitar "Create Main Class"
4. Copiar las carpetas `servidor/`, `modelo/` y `util/` dentro de `src/`
5. Clic derecho en el proyecto → Properties → Run
6. Main Class: `servidor.ServidorChat`
7. Clic derecho → Run (o Shift+F6) → verás en consola:
   ```
   [INFO] Servidor activo en puerto 5000. Esperando clientes...
   ```

### Proyecto ClienteChat

1. Abrir NetBeans → File → New Project → Java → Java Application
2. Nombre: `ClienteChat`
3. Deshabilitar "Create Main Class"
4. Copiar las carpetas `cliente/`, `gui/` y `util/` dentro de `src/`
5. Clic derecho en el proyecto → Properties → Run
6. Main Class: `cliente.ClienteChat`
7. Clic derecho → Run → aparece la ventana de conexion
8. Ingresar: IP = `localhost`, Puerto = `5000`, Nombre = (tu nombre)
9. Click en **Conectar**

> Para probar con multiples clientes: ejecutar ClienteChat varias veces.

---

## Comandos Git y GitHub — Paso a Paso

### 1. Configuracion inicial (solo primera vez)
```bash
git config --global user.email "tucorreo@gmail.com"
git config --global user.name "TuNombre"
git config --global color.ui true
git --version
```

### 2. Crear repositorio local
```bash
cd ChatProject
git init
git status
```

### 3. Agregar archivos y primer commit
```bash
git add -A
git status
git commit -m "feat: proyecto inicial ServidorChat y ClienteChat"
git log --oneline
```

### 4. Crear ramas
```bash
git branch desarrollo
git branch feature/interfaz-swing
git branch -l
git checkout desarrollo
git checkout -b hotfix/validacion-puerto
```

### 5. Hacer cambios en rama y merge
```bash
# Hacer cambios en el codigo...
git add -A
git commit -m "feat: agregar validacion de puerto en cliente"
git checkout main
git merge hotfix/validacion-puerto
git log --oneline --graph
```

### 6. Subir a GitHub
```bash
# 1. Crear repositorio en github.com (sin README)
# 2. Copiar la URL del repositorio
git remote add origin https://github.com/TuUsuario/ChatProject.git
git remote -v
git push -u origin main
git push origin desarrollo
```

### 7. git log avanzado
```bash
git log
git log --oneline
git log --oneline --graph --all
git log -3
git log > historial.txt
```

### 8. git stash
```bash
# Guardar cambios sin hacer commit
git stash
git stash list
git stash apply stash@{0}
git stash drop stash@{0}
```

### 9. Tags (etiquetas de version)
```bash
git tag v1.0
git tag v1.0 -m "Version estable del proyecto de chat"
git tag -l
git push origin v1.0
git tag -d v1.0
```

### 10. Revertir cambios
```bash
git diff
git reset --soft HEAD~1    # Deshacer ultimo commit, mantener cambios en staging
git reset --mixed HEAD~1   # Deshacer, cambios quedan en working area
git reset --hard HEAD~1    # Deshacer todo (cuidado: cambios perdidos)
```

---

## Preguntas Orientadoras — Respuestas

### 1. Aprendizajes obtenidos (minimo 3)

**Aprendizaje 1 — Comunicacion en red con Sockets TCP:**
Aprendí que un Socket es un punto final de comunicacion bidireccional. El ServerSocket escucha en un puerto y acepta conexiones; el Socket del cliente se conecta al servidor. Esto es fundamental en el desarrollo de aplicaciones distribuidas, microservicios y APIs en tiempo real que usaremos en nuestra vida profesional.

**Aprendizaje 2 — Multithreading y concurrencia:**
Comprendí que para atender multiples clientes simultaneamente, cada conexion debe manejarse en un hilo independiente. Sin hilos, el servidor solo podria atender a un cliente a la vez, bloqueando a todos los demas. Este concepto es esencial en servidores web, bases de datos y cualquier sistema que atienda muchos usuarios.

**Aprendizaje 3 — Control de versiones con Git:**
Git no es solo un "guardado" del codigo: es un sistema que permite trabajar en equipo, ramificar funcionalidades, revertir errores y documentar la historia del proyecto. En cualquier empresa de software el uso de Git es obligatorio.

**Relacion profesional:** Todo sistema empresarial (bancario, de salud, e-commerce) usa arquitectura cliente-servidor, multithreading y control de versiones. Estos son fundamentos irremplazables del desarrollo de software.

### 2. Mayor dificultad y estrategias de solucion

**Dificultad:** La mayor dificultad fue coordinar el hilo de escucha del cliente con la interfaz grafica de Swing. Swing requiere que las actualizaciones de la GUI se hagan en el Event Dispatch Thread (EDT), pero el hilo de escucha corre en paralelo.

**Estrategia:** Se uso `SwingUtilities.invokeLater()` para "programar" la actualizacion de la GUI desde el hilo de escucha, de forma thread-safe. Se consulto la documentacion oficial de Java y foros especializados.

---

## Actividad de Trabajo Autonomo — Respuestas (Pressman Cap. 22)

### Los cuatro elementos de un sistema de administracion de configuraciones efectivo:

1. **Identificacion de componentes (Items de Configuracion - CIs):** Identificar todos los elementos del software que deben controlarse: codigo fuente, documentacion, casos de prueba, datos de configuracion.

2. **Control de versiones:** Mecanismo para rastrear y gestionar las distintas versiones de cada CI. Git implementa esto a traves de commits, ramas y tags.

3. **Control de cambios:** Proceso formal para evaluar, aprobar e implementar cambios. Incluye registro de quien hizo que cambio, cuando y por que.

4. **Auditoria de configuracion y revision:** Verificacion de que los items de configuracion estan correctamente construidos y que el proceso se ha seguido adecuadamente.

### Auditoria de configuracion:

Una auditoria de configuracion verifica que un item de configuracion (por ejemplo, una version del software) cumple con sus especificaciones funcionales y fisicas. Confirma que el software entregado es exactamente lo que se acordo construir.

### Diferencia entre auditoria de configuracion y revision tecnica:

- **Revision tecnica:** Evaluacion del contenido tecnico del software (calidad del codigo, algoritmos, arquitectura). Se hace durante el desarrollo.
- **Auditoria de configuracion:** Verifica que el proceso de gestion se ha seguido correctamente y que el producto entregado coincide con lo planificado. Se hace al finalizar.

### Linea de referencia (Baseline) e Item de Configuracion (CI):

- **Item de Configuracion (CI):** Cualquier elemento del proyecto que se pone bajo control de versiones: un archivo .java, un documento de requisitos, un script de BD.
- **Linea de referencia (Baseline):** Una instantanea aprobada del proyecto en un momento especifico. En Git, equivale a un tag como `v1.0`. Sirve como punto de referencia para medir cambios futuros.

### Servicios de un repositorio:

- Almacenamiento y recuperacion de versiones de CIs
- Control de acceso (quien puede leer/escribir)
- Seguimiento de cambios (quien, cuando, que)
- Integracion con herramientas de desarrollo
- Generacion de informes y trazabilidad

### Que debe almacenarse en el repositorio:

Codigo fuente, documentacion (requisitos, diseño, manuales), casos de prueba, scripts de base de datos, archivos de configuracion, herramientas de construccion (build), datos de prueba y cualquier CI del que el proyecto dependa.

---

## Guion para Video en Ingles (1-3 minutos)

```
--- VIDEO SCRIPT ---

[Opening - 0:00-0:20]
"Hello everyone! My name is [Your Name] and today I'm going to present
my Java Chat application, developed for the Programming Workshop course.
This project demonstrates the use of Sockets, Threads, and Git for
version control."

[Theory - 0:20-0:50]
"First, let me explain the key concepts.
A Socket is an endpoint for two-way communication over a network.
In Java, the ServerSocket class listens for incoming connections on a
specific port. When a client connects, we accept the connection and get
a Socket object that represents that specific client.

To handle multiple clients simultaneously, we use Threads. Each client
runs in its own independent thread, allowing the server to serve hundreds
of clients at the same time."

[Demo - 0:50-1:50]
"Let me show you the application in action.
Here is the Server running on port 5000. Now I'll connect the first client
— I enter the server IP, port, and my username. As you can see, the client
connects and appears in the chat.

Now I'll open a second client and connect with a different username.
When I send a message from this client, ALL connected clients receive it
in real time. This is the broadcast mechanism implemented in the
ClienteConectado class."

[Git - 1:50-2:30]
"Version control with Git was essential for this project.
I initialized a repository with 'git init', made commits for each feature
with descriptive messages, created branches for development and features,
and finally pushed everything to GitHub.

Tags like 'v1.0' mark stable versions, and git log shows the complete
history of changes."

[Closing - 2:30-3:00]
"To summarize: this project helped me understand how real-world client-server
applications work, how multithreading enables concurrent connections, and how
Git helps teams collaborate efficiently.

The complete source code is available at: github.com/[YourUser]/ChatProject
Thank you for watching!"
```

---

## Bibliografía APA 7

Deitel, P., & Deitel, H. (2016). *Java cómo programar* (10.ª ed.). Pearson Educación. (Recuperado de base de datos eBooks 7-24)

Git. (2020). *Control de versiones*. https://git-scm.com/book/es/v2/Empezando-Acerca-del-control-de-versiones

Joyanes Aguilar, L., & Zahonero Martínez, I. (2014). *Programación en C/C++, Java y UML* (2.ª ed.). McGraw-Hill. (Recuperado de base de datos eBooks 7-24)

Oracle Corporation. (2023). *Java SE 17 API documentation: java.net.Socket*. https://docs.oracle.com/en/java/docs/api/java.base/java/net/Socket.html

Oracle Corporation. (2023). *Java SE 17 API documentation: java.lang.Thread*. https://docs.oracle.com/en/java/docs/api/java.base/java/lang/Thread.html

Pressman, R. S. (2010). *Ingeniería del software: Un enfoque práctico* (7.ª ed.). McGraw-Hill.

Apache NetBeans. (2023). *NetBeans IDE documentation*. https://netbeans.apache.org/kb/docs/platform/index.html
