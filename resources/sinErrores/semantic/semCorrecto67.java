///[SinErrores]
// Contratos de interfaz: sobrecarga por aridad, metodo generico y no generico con la misma clave
// en interfaces distintas, y satisfaccion por un metodo propio o por el de un ancestro

interface Reloj {
    int ahora();
    void ahora(int valor);
    <T> T primero(T[] datos);
}

class Calendario implements Reloj {
    int ahora;
    int ahora() { return 0; }
    void ahora(int valor) { }
    <T> T primero(T[] datos) { return null; }
}

interface Marcable {
}

interface Rotulable extends Marcable {
    String texto();
}

class Hoja implements Rotulable, Marcable {
    String texto() { return null; }
}

interface Derechista {
    int lado();
}

interface Izquierdista {
    int lado();
}

class Doble implements Derechista, Izquierdista {
    int lado() { return 0; }
}

interface Anidada extends Reloj, Marcable {
}

class Completa implements Anidada {
    int ahora() { return 0; }
    void ahora(int valor) { }
    <T> T primero(T[] datos) { return null; }
}
