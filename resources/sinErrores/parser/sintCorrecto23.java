///[SinErrores]
class Iterador<T> {
    void recorrer() {
        for (Persona p : listaDePersonas) {
            p.saludar();
        }

        for (T item : coleccion) {
            item.procesar();
        }

        for (int i = 0; i < 10; i++) {
            i = i + 1;
        }
    }
}
