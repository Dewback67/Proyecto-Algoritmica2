# Sistema de Optimización Logística y Vial - La Paz

Aplicación Android desarrollada en **Jetpack Compose** y **Kotlin** para la gestión logística, análisis de conectividad urbana, planificación de rutas y optimización de repartos en la ciudad de **La Paz, Bolivia**.

---

## 📋 Descripción del Problema
La distribución de mercancías y la gestión de flotas en una ciudad con topografía accidentada como **La Paz** enfrentan grandes desafíos:
1. **Bloqueos y Cortes Viales**: Interrupciones en las vías que pueden aislar zonas enteras de la ciudad.
2. **Caminos y Rutas Óptimas**: Necesidad de calcular trayectos mínimos entre almacenes y puntos de entrega evitando calles bloqueadas.
3. **Optimización de Reparto (TSP - Travelling Salesperson Problem)**: Determinar la ruta de reparto más corta que visite a múltiples clientes partiendo y regresando al almacén central.

---

## 🗂️ Tabla de Algoritmos y Casos Prácticos

| Algoritmo / Estructura | Caso Práctico en la Aplicación |
| :--- | :--- |
| **Union-Find (Disjoint-Set)** | Pestaña **Conectividad**: Analiza los componentes conexos de la red vial, detecta el impacto de bloqueos de calles en tiempo real y cuantifica zonas aisladas. |
| **Algoritmo de Dijkstra** | Pestaña **Rutas**: Calcula la ruta más corta entre cualquier zona de origen y destino, evitando vías bloqueadas y simulando el avance paso a paso. |
| **Programación Dinámica (DP - Held-Karp)** | Pestaña **Reparto**: Encuentra la ruta de reparto óptima absoluta mediante el algoritmo de Held-Karp con bitmasking ($O(N^2 \cdot 2^N)$), memorizando subproblemas para alta eficiencia. |
| **Vecino Más Cercano (Heurístico TSP)** | Pestaña **Reparto**: Resuelve de forma rápida y voraz rutas de reparto para múltiples clientes (2 a 8 paradas). |
| **Fuerza Bruta (Exacto TSP)** | Pestaña **Reparto**: Evalúa todas las permutaciones posibles como referencia comparativa. |

---

## 🏛️ Arquitectura del Proyecto (Clean Architecture & MVVM)

El proyecto está organizado bajo los principios de **Clean Architecture** y el patrón **MVVM (Model-View-ViewModel)**, desacoplando la lógica de negocio de la interfaz de usuario:

```text
com.example.logistica/
├── core/
│   ├── data/        # Repositorios estáticos (Grafo urbano de La Paz)
│   ├── domain/      # Entidades (CityGraph, Road, Zone, PathResult, AlgorithmStep) y contratos
│   ├── navigation/  # Navegación y elementos de la barra inferior
│   └── ui/          # Componentes reutilizables (CityMap con OSMDroid, StepControls, StepPlayer)
├── feature/
│   ├── connectivity/ # Análisis de red vial (UnionFind, AnalyzeConnectivityUseCase)
│   ├── routing/      # Planificación de rutas (DijkstraShortestPathFinder)
│   └── delivery/     # Optimización de reparto (DistanceMatrix, DpTspSolver, NearestNeighborSolver, BruteForceSolver)
└── di/              # Inyección de dependencias (AppContainer, ViewModelFactory)
```

---

## ⚙️ Características Técnicas Clave
- **Estado Sobreviviente**: Los ViewModels gestionan el estado mediante `StateFlow` y las operaciones pesadas (como la construcción de la `DistanceMatrix` y el DP Held-Karp) se ejecutan en hilos secundarios (`Dispatchers.Default`) para evitar bloqueos en la interfaz de usuario (`UI Thread`).
- **Mapas Interactivos**: Integración con **OSMDroid** (`CityMap`) para visualización geográfica de zonas, marcadores y trazado de polílines de rutas.
- **Reproducción Paso a Paso**: `StepPlayer` y `StepControls` permiten inspeccionar visualmente la ejecución de los algoritmos (nodos visitados, aristas relajadas y transiciones de estados DP).

---

## ⏱️ Complejidad Algorítmica

| Algoritmo | Complejidad Temporal | Complejidad Espacial | Descripción |
| :--- | :--- | :--- | :--- |
| **Union-Find** | $O(N \cdot \alpha(N))$ | $O(N)$ | Casi lineal gracias a la compresión de caminos y unión por rango. |
| **Dijkstra** | $O((V + E) \log V)$ | $O(V + E)$ | Eficiente con cola de prioridad (`PriorityQueue`) para grafos dispersos. |
| **Programación Dinámica (Held-Karp)** | $O(N^2 \cdot 2^N)$ | $O(N \cdot 2^N)$ | Algoritmo exacto óptimo mediante máscaras de bits y memorización de subconjuntos. |
| **Vecino Más Cercano** | $O(N^2)$ | $O(N)$ | Heurística voraz (*greedy*) sobre $N$ paradas de entrega. |
| **Fuerza Bruta TSP** | $O(N!)$ | $O(N)$ | Explora $N!$ permutaciones (restringido a $\le 8$ paradas por rendimiento). |

---

## 🚀 Cómo Ejecutar el Proyecto

1. **Requisitos**:
   - Android Studio (versión Jellyfish o superior recomendada).
   - JDK 17 o superior.
   - Android SDK (API 24 o superior).

2. **Compilación y Ejecución**:
   - Clona o abre el proyecto en Android Studio.
   - Sincroniza el proyecto con Gradle (`File > Sync Project with Gradle Files`).
   - Conecta un dispositivo físico o inicia un emulador Android (API 24+).
   - Ejecuta la aplicación utilizando la tarea Gradle `app:assembleDebug` o haciendo clic en el botón **Run** ▶️ en Android Studio.

3. **Ejecutar Pruebas Unitarias**:
   - Ejecuta la tarea Gradle `app:testDebugUnitTest` para verificar todas las pruebas automatizadas (Dijkstra, Union-Find y Solvers TSP con DP).
