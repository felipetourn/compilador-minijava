///[Error:.|6]
// la llamada al constructor del padre es una sentencia y no puede encadenarse

class Alfa {
    Alfa() {
        super().toString();
    }
}
