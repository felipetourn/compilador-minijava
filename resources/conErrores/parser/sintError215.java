///[Error:public|7]
// Recuperacion en un miembro: tras el error se consume el punto y coma de corte y el resto del
// cuerpo se sigue analizando. Si el punto no se consumiera, la llave de cierre fallaria y se
// reportaria un segundo error espurio

class Alfa {
    public public int x;
    int y;
}
