# Laboratorio 4 — Sistema de gestión de rutas y distancias

**Asignatura:** Diseño y Análisis: Estructuras de Datos y Algoritmos (SER222)  
**Universidad:** Universidad Francisco Gavidia — Programa UFG–ASU 3+1  
**Docente:** MBA. René Antonio Iraheta Reyes  
**Integrantes:** Samuel Darío González Masferrer – GM100224 y Jonathan Steve Mendoza García — MG101125  
**Repositorio:** https://github.com/SMZL2024/SER222-LAB4-

## 1. Descripción

Aplicación de consola escrita en Java para modelar la red de edificios y caminos de un campus universitario mediante un **grafo ponderado no dirigido**.

Cada edificio constituye un vértice identificado por un código único; cada camino constituye una arista cuyo peso representa una distancia positiva en metros. El objetivo es administrar estos datos y resolver consultas sobre rutas y distancias.

## 2. Requerimientos y funcionalidades

El sistema está organizado para proporcionar:

- **Edificios:** registrar, listar, buscar y evitar identificadores duplicados.
- **Caminos:** crear conexiones bidireccionales, consultar distancias directas, listar caminos y evitar aristas repetidas o conexiones de un edificio consigo mismo.
- **Estructura del grafo:** visualizar las listas de adyacencia y los pesos de sus conexiones.
- **Operaciones con distancias:** sumar el recorrido indicado por el usuario, obtener la ruta más corta mediante **Dijkstra** y consultar la **conexión directa** más larga desde un edificio.
- **Interfaz:** menú de consola con submenús, validación de entradas y opción para volver sin finalizar el programa.

> **Comprobación previa a la entrega:** confirmar que todas estas opciones funcionan con la implementación definitiva de `GrafoPonderado` y `Edificio`. Este README describe el diseño y los requisitos; no sustituye las pruebas de integración.

## 3. Tecnologías

| Tecnología | Uso |
| --- | --- |
| Java 17 o superior | Lenguaje y `record` para resultados inmutables |
| Apache Maven | Compilación y estructura del proyecto |
| Apache NetBeans | Entorno de desarrollo |
| Git y GitHub | Control de versiones, ramas y Pull Requests |
| `HashMap`, `List`, `PriorityQueue` | Representación del grafo y búsqueda de rutas |

## 4. Estructura del proyecto

```text
SER222-LAB4-/
├── pom.xml
├── README.md
├── src/
│   ├── main/java/edu/ufg/lab4/
│   │   ├── Main.java
│   │   ├── modelo/Edificio.java
│   │   ├── grafo/GrafoPonderado.java
│   │   ├── servicio/ServicioRutas.java
│   │   ├── servicio/ResultadoRuta.java
│   │   └── ui/MenuConsola.java
│   └── test/java/edu/ufg/lab4/
├── docs/
│   └── evidencias-git/    # Generado por el script de evidencia
└── scripts/
    └── exportar_evidencia_git.sh
```

### Responsabilidades de las clases

| Clase | Responsabilidad |
| --- | --- |
| `Main` | Punto de entrada de la aplicación |
| `MenuConsola` | Interacción con el usuario, menús y entrada de datos |
| `Edificio` | Entidad que representa un vértice del campus |
| `GrafoPonderado` | Registro de vértices, aristas y listas de adyacencia |
| `ServicioRutas` | Cálculo de rutas y búsqueda de la menor distancia |
| `ResultadoRuta` | Resultado inmutable: secuencia de edificios y distancia total |

## 5. Compilación y ejecución

**Requisitos previos:** JDK 17+ y Maven instalados.

Clonar el repositorio:

```bash
git clone https://github.com/SMZL2024/SER222-LAB4-.git
cd SER222-LAB4-
```

Compilar desde la raíz (donde está `pom.xml`):

```bash
mvn clean package
```

Ejecutar la clase principal:

```bash
java -cp target/classes edu.ufg.lab4.Main
```

**NetBeans:** `File → Open Project`, seleccionar la carpeta del repositorio y ejecutar `Main.java` cuando el proyecto compile. El archivo JAR generado por Maven no se configura aquí como ejecutable mediante `java -jar`.

## 6. Diseño del grafo y algoritmos

- **Grafo no dirigido:** una conexión `E01–E02` se registra en ambos sentidos.
- **Lista de adyacencia:** cada código de edificio tiene asociados los códigos vecinos y sus distancias.
- **Validaciones:** se comprueba la existencia de edificios, se rechazan conexiones duplicadas, lazos y pesos no positivos o no finitos.
- **Ruta ingresada:** se suman los pesos de las aristas consecutivas; si falta una conexión, se informa el error.
- **Dijkstra:** calcula distancias mínimas utilizando una `PriorityQueue` para seleccionar la siguiente distancia candidata. Reconstruye el recorrido a partir de los predecesores.
- **Conexión más larga:** busca **la arista directa de mayor peso** de un edificio; no busca el camino más largo del grafo.

## 7. Datos de ejemplo y comprobaciones

El enunciado utiliza cinco edificios y seis caminos:

| Origen | Destino | Distancia |
| --- | --- | ---: |
| E01 | E02 | 120 m |
| E01 | E03 | 250 m |
| E02 | E04 | 100 m |
| E03 | E04 | 150 m |
| E04 | E05 | 200 m |
| E02 | E05 | 300 m |

Resultados **esperados con esos datos**:

| Consulta | Resultado esperado |
| --- | --- |
| Distancia directa E01 → E02 | 120 m |
| Ruta E01 → E02 → E04 → E05 | 420 m |
| Ruta E01 → E03 → E04 → E05 | 600 m |
| Distancia mínima E01 → E05 (Dijkstra) | 420 m |
| Conexión directa más larga desde E01 | E03, 250 m |

**Nota:** existen al menos dos recorridos con distancia mínima de 420 m: `E01 → E02 → E05` y `E01 → E02 → E04 → E05`. Cualquiera de los dos es válido si el algoritmo devuelve la distancia correcta.

También deben verificarse: edificios duplicados, caminos repetidos en sentido inverso, edificios inexistentes, distancias inválidas y vértices desconectados.

## 8. Organización del trabajo en equipo

| Integrante | Módulos asignados | Rama de trabajo |
| --- | --- | --- |
| Samuel Darío González Masferrer | `Main`, `MenuConsola`, `ServicioRutas`, `ResultadoRuta` | `feat/algoritmos-y-consola` |
| Jonathan Steve Mendoza García | `Edificio`, `GrafoPonderado` | `feat/grafo-y-edificios` |

El trabajo se distribuye por responsabilidades y se integra mediante GitHub Pull Requests. Los commits identifican autor, fecha y cambios; la revisión de PR permite comprobar la integración de los módulos.

**Historial y evidencia:** ver la sección **Commits** y **Pull requests** del repositorio, así como los archivos de `docs/evidencias-git/` cuando se ejecute `scripts/exportar_evidencia_git.sh`.

## 9. Documentación y entrega

Para producir evidencia local del trabajo colaborativo:

```bash
bash scripts/exportar_evidencia_git.sh
```

El script genera archivos de texto con commits, autores, ramas y cambios. Si GitHub CLI (`gh`) está instalado y autenticado, también exporta las Pull Requests en JSON.

Para la entrega académica, incluir el código fuente, `pom.xml`, este README, el reporte de Git y las pruebas o capturas de consola que correspondan. Omitir `target/` y otras salidas de compilación.

---

**Referencia:** *Laboratorio 4 — Diseño y Análisis: Estructuras de Datos y Algoritmos*, Universidad Francisco Gavidia, enunciado de grafos ponderados en Java.
