///[SinErrores]
// Sobrecarga y redefinicion: la clave es (nombre, aridad), la visibilidad no forma parte de la
// signatura, los miembros privados no se heredan y un atributo y un metodo pueden llamarse igual

class Padre {
    private int oculto;
    private void fuera() { }
    void mostrar() { }
    void mostrar(int n) { }
    void mostrar(String s, char c) { }
    static void crear() { }
    int valor;
}

class Hijo extends Padre {
    public void mostrar() { }
    public void mostrar(int n) { }
    public void mostrar(String s, char c) { }
    static void crear(int n) { }
    int valor() { }
    void fuera() { }
    String toString() { }
}

class Nieto extends Hijo {
    String toString() { }
    void mostrar() { }
}

interface Rotulo {
    String toString();
}

class Etiqueta implements Rotulo {
    String toString() { }
}
