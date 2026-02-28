package expert.auto.ariana;

/**
 * Clasa Masina reprezinta entitatea principala pentru stocarea datelor auto.
 * Aceasta este utilizata pentru maparea datelor din fisierul text in obiecte Java.
 */
public class Masina {

    private String serieSasiu;
    private String marca;
    private String model;
    private double pret;
    private int cp;
    private int km;
    private String combustibil;
    private String status;
    private String numeClient;
    private String prenumeClient;

    /**
     * Constructor fara parametri necesar pentru initializari implicite.
     */
    public Masina()
    {
    }

    /**
     * Constructor complet pentru crearea unui obiect masina cu toate datele.
     * * @param serieSasiu Codul unic de identificare al masinii
     * @param marca Brand-ul masinii
     * @param model Modelul specific
     * @param pret Pretul de vanzare in Euro
     * @param cp Puterea motorului in Cai Putere
     * @param km Numarul de kilometri parcursi
     * @param combustibil Tipul de combustibil utilizat
     * @param status Starea masinii (DISPONIBIL/VANDUT/INCHIRIAT)
     * @param numeClient Numele persoanei care a cumparat/inchiriat
     * @param prenumeClient Prenumele persoanei care a cumparat/inchiriat
     */
    public Masina(String serieSasiu, String marca, String model, double pret, int cp, int km,
                  String combustibil, String status, String numeClient, String prenumeClient)
    {
        this.serieSasiu = serieSasiu;
        this.marca = marca;
        this.model = model;
        this.pret = pret;
        this.cp = cp;
        this.km = km;
        this.combustibil = combustibil;
        this.status = status;
        this.numeClient = numeClient;
        this.prenumeClient = prenumeClient;
    }

    /**
     * Returneaza seria de sasiu a masinii.
     * @return String reprezentand seria
     */
    public String getSerieSasiu()
    {
        return serieSasiu;
    }

    /**
     * Seteaza seria de sasiu a masinii.
     * @param serieSasiu Noua serie de sasiu
     */
    public void setSerieSasiu(String serieSasiu)
    {
        this.serieSasiu = serieSasiu;
    }

    /**
     * Returneaza marca masinii.
     * @return String marca
     */
    public String getMarca()
    {
        return marca;
    }

    public void setMarca(String marca)
    {
        this.marca = marca;
    }

    /**
     * Returneaza modelul masinii.
     * @return String model
     */
    public String getModel()
    {
        return model;
    }

    public void setModel(String model)
    {
        this.model = model;
    }

    /**
     * Returneaza pretul masinii.
     * @return double pret
     */
    public double getPret()
    {
        return pret;
    }

    public void setPret(double pret)
    {
        this.pret = pret;
    }

    /**
     * Returneaza caii putere ai masinii.
     * @return int cp
     */
    public int getCp()
    {
        return cp;
    }

    public void setCp(int cp)
    {
        this.cp = cp;
    }

    /**
     * Returneaza kilometrajul masinii.
     * @return int km
     */
    public int getKm()
    {
        return km;
    }

    public void setKm(int km)
    {
        this.km = km;
    }

    /**
     * Returneaza tipul de combustibil.
     * @return String combustibil
     */
    public String getCombustibil()
    {
        return combustibil;
    }

    public void setCombustibil(String combustibil)
    {
        this.combustibil = combustibil;
    }

    /**
     * Returneaza statusul curent al masinii.
     * @return String status
     */
    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    /**
     * Returneaza numele clientului asociat masinii.
     * @return String nume
     */
    public String getNumeClient()
    {
        return numeClient;
    }

    public void setNumeClient(String numeClient)
    {
        this.numeClient = numeClient;
    }

    /**
     * Returneaza prenumele clientului asociat masinii.
     * @return String prenume
     */
    public String getPrenumeClient()
    {
        return prenumeClient;
    }

    public void setPrenumeClient(String prenumeClient)
    {
        this.prenumeClient = prenumeClient;
    }
}