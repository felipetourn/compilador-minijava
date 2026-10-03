///[Error:m|9]
// El tipo base de un arreglo forma parte de la signatura

class Padre {
    void m(int[] datos) { }
}

class Alfa extends Padre {
    void m(Object[] datos) { }
}
