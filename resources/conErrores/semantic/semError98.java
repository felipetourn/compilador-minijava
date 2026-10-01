///[Error:String|19]
// Tipo predefinido no generico en el tercer nivel de un retorno de interfaz

class Caja<T> {
    T get() { }
}

class Lista<T> {
}

class Beta {
}

interface Fuente<T> {
    Lista<T> dar();
}

interface Canal {
    Caja<Lista<String<T>>> abrir();
}
