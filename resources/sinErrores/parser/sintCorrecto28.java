///[SinErrores]
class Empleado {
    public Persona jefe;
    private Persona[] subordinados;
    public Persona colega;
    public Persona asistente;

    public Empleado() {
    }

    private void trabajar() {
    }

    public static Empleado contratar() {
        return new Empleado();
    }
}

class Persona {
}
