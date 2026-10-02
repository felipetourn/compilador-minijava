///[Error:T|6]
// El parametro de tipo de un metodo de interfaz no es visible en otro metodo

interface Servicio {
    <T> T dar();
    void tomar(T x);
}
