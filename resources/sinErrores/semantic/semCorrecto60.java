///[SinErrores]
// Entidades predefinidas: Object, String y System usadas como tipos declarados, como ancestros
// de una clase y como argumentos genericos

class ExtiendeSistema extends System {
}

class ExtiendeTexto extends String {
    String nombre;
    String etiqueta() { return null; }
}

interface Muestra {
    void mostrar(String s);
}

class Consola implements Muestra {
    System salida;
    String[] historial;
    Object[] refs;
    void mostrar(String s) { }
}

class Contenedor<T> {
    T dato;
    Object referencia;
    String texto;
}

class Bodega extends Contenedor<String> {
}

interface Almacen<T> {
    T sacar(Object clave);
}

class Deposito implements Almacen<String> {
    String sacar(Object clave) { return null; }
}
