///[Error:A|5]
// Parametro de tipo repetido en un metodo de interfaz

interface Servicio {
    <A, B, A> void m(A x, B y);
}
