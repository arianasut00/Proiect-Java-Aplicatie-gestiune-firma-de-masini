package expert.auto.ariana;

/**
 * Clasa Utilizator reprezinta o persoana care foloseste aplicatia.
 * Aceasta defineste credentialele si nivelul de acces (rolul).
 */
public class Utilizator
{
    private String username;
    private String parola;
    private String rol; //"ADMIN" sau "CLIENT"

    /**
     * Constructor fara parametri necesar pentru initializari.
     */
    public Utilizator()
    {
    }

    /**
     * Constructor cu parametri pentru crearea unui utilizator.
     * @param username Numele de utilizator pentru login
     * @param parola Parola contului
     * @param rol Rolul atribuit (ADMIN sau CLIENT)
     */
    public Utilizator(String username, String parola, String rol)
    {
        this.username = username;
        this.parola = parola;
        this.rol = rol;
    }

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getParola()
    {
        return parola;
    }

    public void setParola(String parola)
    {
        this.parola = parola;
    }

    public String getRol()
    {
        return rol;
    }

    public void setRol(String rol)
    {
        this.rol = rol;
    }
}