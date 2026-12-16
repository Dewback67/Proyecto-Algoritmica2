package com.example.logistica.feature.connectivity.domain

/**
 * Estructura de datos Disjoint-Set / Union-Find con compresión de caminos y unión por rango.
 *
 * @param elements Colección de identificadores únicos de elementos (IDs de zonas).
 */
class UnionFind(elements: Collection<Int>) {

    // Arreglo/Mapa que almacena el padre directo de cada nodo
    private val parent: MutableMap<Int, Int> = mutableMapOf()

    // Arreglo/Mapa que almacena el rango (profundidad estimada) de cada árbol
    private val rank: MutableMap<Int, Int> = mutableMapOf()

    init {
        // Inicialización: cada elemento empieza siendo su propio padre con rango 0
        for (element in elements) {
            parent[element] = element
            rank[element] = 0
        }
    }

    /**
     * Busca la raíz/representante del conjunto al que pertenece [element].
     * Aplica compresión de caminos haciendo que los nodos intermedios apunten directamente a la raíz.
     *
     * @param element ID del elemento a consultar.
     * @return ID del nodo raíz del componente.
     */
    fun find(element: Int): Int {
        val p = parent[element] ?: return element
        if (p != element) {
            // Compresión de caminos: recursión para aplanar el árbol de búsqueda
            parent[element] = find(p)
        }
        return parent[element]!!
    }

    /**
     * Une los conjuntos de los elementos [x] e [y] utilizando unión por rango.
     *
     * @param x ID del primer elemento.
     * @param y ID del segundo elemento.
     * @return Verdadero si los elementos estaban en componentes distintos y se unieron;
     *         Falso si ya pertenecían al mismo componente.
     */
    fun union(x: Int, y: Int): Boolean {
        val rootX = find(x)
        val rootY = find(y)

        // Si ya tienen la misma raíz, no se requiere unión
        if (rootX == rootY) return false

        // Unión por rango: conectar el árbol con menor profundidad debajo del árbol con mayor profundidad
        val rankX = rank[rootX] ?: 0
        val rankY = rank[rootY] ?: 0

        if (rankX < rankY) {
            parent[rootX] = rootY
        } else if (rankX > rankY) {
            parent[rootY] = rootX
        } else {
            parent[rootY] = rootX
            rank[rootX] = rankX + 1
        }
        return true
    }

    /**
     * Devuelve el mapa de asignación actual de cada elemento a su representante/raíz de grupo.
     * Utilizado para colorear componentes en la interfaz visual.
     */
    fun getGroupsMap(): Map<Int, Int> {
        return parent.keys.associateWith { find(it) }
    }

    /**
     * Agrupa y devuelve la lista de componentes conexos resultantes.
     */
    fun getConnectedComponents(): List<List<Int>> {
        return parent.keys
            .groupBy { find(it) }
            .values
            .map { it.sorted() }
    }
}
