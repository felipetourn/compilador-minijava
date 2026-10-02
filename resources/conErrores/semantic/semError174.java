///[Error:T|5]
// El parametro de tipo de la clase tampoco puede aparecer anidado en un parametro de un metodo estatico

class Caja<T> {
    static void poner(Caja<Caja<T>> c) { }
}
