///[Error:>|6]
// instanceof no admite argumentos genericos a la derecha: el < se toma como operador binario

class Caja<T> {
    boolean m(Object o) {
        return o instanceof Caja<String>;
    }
}
