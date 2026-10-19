///[Error:T|6]
// instanceof no admite un parametro de tipo a la derecha

class Caja<T> {
    boolean m(Object o) {
        return o instanceof T;
    }
}
