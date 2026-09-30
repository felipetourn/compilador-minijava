///[Error:=|5]
// Asignacion en la inicializacion de un for con var
class Clase1 {
    void m() {
        for (var i = j = 0; i < 10; i++) ;
    }
}