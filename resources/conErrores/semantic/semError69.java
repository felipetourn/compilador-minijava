///[Error:cargar|9]
// Redefinicion con distinta cantidad de dimensiones en un parametro

class Padre {
    void cargar(int[] valores) { }
}

class Hijo extends Padre {
    void cargar(int[][] valores) { }
}
