///[Error:(|6]
// la llamada al constructor del padre no puede usarse como expresion

class Alfa {
    Alfa() {
        int x = super(1);
    }
}
