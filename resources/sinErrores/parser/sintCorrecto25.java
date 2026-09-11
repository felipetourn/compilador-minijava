///[SinErrores]
class Contenedor<T> {
    Lista<Persona> personas;
    Mapa<Persona> registro = new Mapa<Persona>();
    Mapa<T> generico = new Mapa<>();

    Lista<Persona> obtener() {
        return personas;
    }
}
