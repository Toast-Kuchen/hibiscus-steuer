package hibiscus.steuer.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Ein Knoten im Kategoriebaum des Plugins: eine Kategorie aus Hibiscus mit der Entscheidung des Benutzers
 * (ESt-wirksam ja, nein oder noch offen) und dem zugeordneten Posten.
 *
 * Ohne eigene Entscheidung erbt eine Kategorie von der Oberkategorie. "Eigen" ist, was der Benutzer bei dieser
 * Kategorie selbst gesetzt hat; "wirksam" ist, was nach dem Erben gilt.
 */
public class KategorieKnoten
{
  private final int id;
  private final String name;
  private final Integer elternId;
  private final int typ;
  private boolean neu;
  private boolean geloescht;

  private Boolean estEigen;
  private Posten postenEigen;

  private Boolean estWirksam;
  private boolean estGeerbt;
  private Posten postenWirksam;
  private boolean postenGeerbt;

  private KategorieKnoten eltern;
  private final List<KategorieKnoten> kinder = new ArrayList<KategorieKnoten>();

  /**
   * @param id die Kennung der Kategorie in Hibiscus.
   * @param name der Name.
   * @param elternId die Kennung der Oberkategorie oder null.
   * @param typ die Art wie in Hibiscus (0 Ausgabe, 1 Einnahme, 2 egal).
   */
  public KategorieKnoten(int id, String name, Integer elternId, int typ)
  {
    this.id = id;
    this.name = name == null ? "" : name;
    this.elternId = elternId;
    this.typ = typ;
  }

  /**
   * @return die Kennung in Hibiscus.
   */
  public int getId()
  {
    return this.id;
  }

  /**
   * @return der Name.
   */
  public String getName()
  {
    return this.name;
  }

  /**
   * @return die Kennung der Oberkategorie oder null.
   */
  public Integer getElternId()
  {
    return this.elternId;
  }

  /**
   * @return true, wenn die Kategorie beim letzten Einlesen neu dazugekommen ist.
   */
  public boolean isNeu()
  {
    return this.neu;
  }

  /**
   * @param neu true, wenn die Kategorie beim letzten Einlesen neu dazugekommen ist.
   */
  public void setNeu(boolean neu)
  {
    this.neu = neu;
  }

  /**
   * @return true, wenn die Kategorie in Hibiscus nicht mehr vorhanden ist.
   */
  public boolean isGeloescht()
  {
    return this.geloescht;
  }

  /**
   * @param geloescht true, wenn die Kategorie in Hibiscus nicht mehr vorhanden ist.
   */
  public void setGeloescht(boolean geloescht)
  {
    this.geloescht = geloescht;
  }

  /**
   * @return die eigene Entscheidung: TRUE ESt-wirksam, FALSE bewusst nicht, null keine (erbt oder offen).
   */
  public Boolean getEstEigen()
  {
    return this.estEigen;
  }

  /**
   * @param est die eigene Entscheidung (siehe {@link #getEstEigen()}).
   */
  public void setEstEigen(Boolean est)
  {
    this.estEigen = est;
  }

  /**
   * @return der eigene Posten oder null.
   */
  public Posten getPostenEigen()
  {
    return this.postenEigen;
  }

  /**
   * @param posten der eigene Posten oder null.
   */
  public void setPostenEigen(Posten posten)
  {
    this.postenEigen = posten;
  }

  /**
   * @return die Entscheidung, die gilt (eigene oder geerbte); null, wenn noch nichts entschieden ist.
   */
  public Boolean getEstWirksam()
  {
    return this.estWirksam;
  }

  /**
   * @return true, wenn die wirksame Entscheidung von einer Oberkategorie kommt.
   */
  public boolean isEstGeerbt()
  {
    return this.estGeerbt;
  }

  /**
   * @return der Posten, der gilt (eigener oder geerbter), oder null.
   */
  public Posten getPostenWirksam()
  {
    return this.postenWirksam;
  }

  /**
   * @return true, wenn der wirksame Posten von einer Oberkategorie kommt.
   */
  public boolean isPostenGeerbt()
  {
    return this.postenGeerbt;
  }

  /**
   * @return die Oberkategorie im Baum oder null.
   */
  public KategorieKnoten getEltern()
  {
    return this.eltern;
  }

  /**
   * @return die Unterkategorien im Baum.
   */
  public List<KategorieKnoten> getKinder()
  {
    return this.kinder;
  }

  /**
   * H\u00e4ngt einen Knoten als Unterkategorie an.
   * @param kind der Knoten.
   */
  public void add(KategorieKnoten kind)
  {
    kind.eltern = this;
    this.kinder.add(kind);
  }

  /**
   * Berechnet die wirksame Entscheidung und den wirksamen Posten dieses Knotens und aller darunter aus den eigenen
   * Werten und denen der Oberkategorien. Wird auf den Wurzeln aufgerufen, nachdem der Baum aufgebaut ist.
   */
  public void berechne()
  {
    if (this.estEigen != null)
    {
      this.estWirksam = this.estEigen;
      this.estGeerbt = false;
    }
    else if (this.eltern != null && this.eltern.estWirksam != null)
    {
      this.estWirksam = this.eltern.estWirksam;
      this.estGeerbt = true;
    }
    else
    {
      this.estWirksam = null;
      this.estGeerbt = false;
    }

    if (this.postenEigen != null)
    {
      this.postenWirksam = this.postenEigen;
      this.postenGeerbt = false;
    }
    else if (this.eltern != null && this.eltern.postenWirksam != null)
    {
      this.postenWirksam = this.eltern.postenWirksam;
      this.postenGeerbt = true;
    }
    else
    {
      this.postenWirksam = null;
      this.postenGeerbt = false;
    }

    for (KategorieKnoten k : this.kinder)
      k.berechne();
  }

  /**
   * @return true, wenn die Kategorie f\u00fcr die Steuer z\u00e4hlt (wirksam angehakt).
   */
  public boolean isEst()
  {
    return Boolean.TRUE.equals(this.estWirksam);
  }

  /**
   * @return die Art als Text f\u00fcr die Spalte.
   */
  public String getArt()
  {
    switch (this.typ)
    {
      case 0:
        return "Ausgabe";
      case 1:
        return "Einnahme";
      default:
        return "";
    }
  }

  /**
   * @return der Zustand als Text f\u00fcr die Spalte, zum Beispiel "ESt", "nicht ESt (geerbt)" oder "offen (neu)".
   */
  public String getStatus()
  {
    String s;
    if (Boolean.TRUE.equals(this.estWirksam))
      s = this.estGeerbt ? "ESt (geerbt)" : "ESt";
    else if (Boolean.FALSE.equals(this.estWirksam))
      s = this.estGeerbt ? "nicht ESt (geerbt)" : "nicht ESt";
    else
      s = this.neu ? "offen (neu)" : "offen";
    if (this.geloescht)
      s = s + ", nicht mehr in Hibiscus";
    return s;
  }

  /**
   * @return der Posten als Text f\u00fcr die Spalte; leer, wenn keiner gilt.
   */
  public String getPosten()
  {
    if (this.postenWirksam == null)
      return "";
    return this.postenWirksam.getAnzeige() + (this.postenGeerbt ? " (geerbt)" : "");
  }

  /**
   * @return eine flache Kopie ohne Unterkategorien und Oberkategorie, mit allen Werten. F\u00fcr gefilterte Ansichten.
   */
  public KategorieKnoten kopie()
  {
    KategorieKnoten k = new KategorieKnoten(this.id, this.name, this.elternId, this.typ);
    k.neu = this.neu;
    k.geloescht = this.geloescht;
    k.estEigen = this.estEigen;
    k.postenEigen = this.postenEigen;
    k.estWirksam = this.estWirksam;
    k.estGeerbt = this.estGeerbt;
    k.postenWirksam = this.postenWirksam;
    k.postenGeerbt = this.postenGeerbt;
    return k;
  }
}
