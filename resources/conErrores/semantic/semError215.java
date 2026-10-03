///[Error:T|5]
// El parametro de tipo de una clase no puede usarse en un metodo estatico, ni en una subclase

class Caja<T> {
    static T crear() { }
}

final class CajaHija extends Caja<String> {
}
