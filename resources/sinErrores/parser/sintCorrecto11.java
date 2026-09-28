///[SinErrores]
class Caja<T>{
    Lista<T> contenido;
    Caja<Lista<T>> anidado;
    Caja<Lista<Mapa<Persona>>> profundo;
    T dato;
    static void m(){
        var a = new Caja<>();
        var b = new Caja<Persona>();
        var c = new Caja<Lista<T>>();
        Lista<Persona> d;
        d = new Lista<>();
    }
    Caja<Persona> devolver(Lista<T> x){ }
}

class Persona {
}

class Lista<T> {
}

class Mapa<T> {
}
