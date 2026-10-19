///[Error:[|6]
// instanceof no admite un tipo arreglo a la derecha

class Alfa {
    boolean m(Object o) {
        return o instanceof Alfa[];
    }
}
