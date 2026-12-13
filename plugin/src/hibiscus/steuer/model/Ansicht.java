package hibiscus.steuer.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Filtert den Kategoriebaum f\u00fcr die Anzeige: nach einem Suchtext im Namen und nach einem Zustand. Ein Knoten bleibt
 * sichtbar, wenn er selbst passt oder ein Knoten darunter passt (so sieht man den Weg zu einem Treffer).
 * Das Ergebnis besteht aus Kopien; der urspr\u00fcngliche Baum bleibt unver\u00e4ndert.
 */
public class Ansicht
{
  /**
   * Zustandsfilter.
   */
  public enum Filter
  {
    ALLE("Alle Kategorien"),
    EST("ESt-wirksam"),
    OFFEN("Noch offen"),
    OHNE_POSTEN("ESt-wirksam ohne Posten"),
    GELOESCHT("Nicht mehr in Hibiscus");

    private final String text;

    Filter(String text)
    {
      this.text = text;
    }

    /**
     * @return die Beschriftung in der Auswahl.
     */
    public String getText()
    {
      return this.text;
    }

    /**
     * @see java.lang.Enum#toString()
     */
    public String toString()
    {
      return this.text;
    }

    /**
     * @param k der Knoten.
     * @return true, wenn der Knoten zum Filter passt.
     */
    public boolean passt(KategorieKnoten k)
    {
      switch (this)
      {
        case EST:
          return k.isEst();
        case OFFEN:
          return k.getEstWirksam() == null && !k.isGeloescht();
        case OHNE_POSTEN:
          return k.isEst() && k.getPostenWirksam() == null;
        case GELOESCHT:
          return k.isGeloescht();
        default:
          return true;
      }
    }
  }

  private Ansicht()
  {
    // nur statische Funktionen
  }

  /**
   * Liefert die gefilterten Wurzeln als Kopien.
   * @param wurzeln die Wurzeln des vollst\u00e4ndigen Baums.
   * @param suche Suchtext (Teil des Namens, Gro\u00df- und Kleinschreibung egal); null oder leer: kein Suchfilter.
   * @param filter der Zustandsfilter; null wie ALLE.
   * @return die sichtbaren Wurzeln mit ihren sichtbaren Unterkategorien.
   */
  public static List<KategorieKnoten> filtern(List<KategorieKnoten> wurzeln, String suche, Filter filter)
  {
    String s = suche == null ? "" : suche.trim().toLowerCase(Locale.ROOT);
    Filter f = filter == null ? Filter.ALLE : filter;
    List<KategorieKnoten> ergebnis = new ArrayList<KategorieKnoten>();
    for (KategorieKnoten w : wurzeln)
    {
      KategorieKnoten k = kopieren(w, s, f);
      if (k != null)
        ergebnis.add(k);
    }
    return ergebnis;
  }

  private static KategorieKnoten kopieren(KategorieKnoten k, String suche, Filter filter)
  {
    List<KategorieKnoten> kinder = new ArrayList<KategorieKnoten>();
    for (KategorieKnoten kind : k.getKinder())
    {
      KategorieKnoten c = kopieren(kind, suche, filter);
      if (c != null)
        kinder.add(c);
    }
    boolean selbst = filter.passt(k) && (suche.length() == 0 || k.getName().toLowerCase(Locale.ROOT).contains(suche));
    if (!selbst && kinder.isEmpty())
      return null;
    KategorieKnoten kopie = k.kopie();
    for (KategorieKnoten kind : kinder)
      kopie.add(kind);
    return kopie;
  }

  /**
   * Sammelt alle Knoten des Baums, die als ESt-wirksam gelten (wirksam angehakt).
   * @param wurzeln die Wurzeln.
   * @return die Knoten in Baumreihenfolge.
   */
  public static List<KategorieKnoten> angehakte(List<KategorieKnoten> wurzeln)
  {
    List<KategorieKnoten> liste = new ArrayList<KategorieKnoten>();
    sammle(wurzeln, liste);
    return liste;
  }

  /**
   * Z\u00e4hlt die Kategorien des Baums nach Zustand.
   * @param wurzeln die Wurzeln des vollst\u00e4ndigen Baums.
   * @return Z\u00e4hler: [0] alle, [1] ESt-wirksam, [2] noch offen, [3] ESt-wirksam ohne Posten, [4] nicht mehr in Hibiscus.
   */
  public static int[] zaehle(List<KategorieKnoten> wurzeln)
  {
    int[] z = new int[5];
    zaehle(wurzeln, z);
    return z;
  }

  private static void zaehle(List<KategorieKnoten> knoten, int[] z)
  {
    for (KategorieKnoten k : knoten)
    {
      z[0]++;
      if (k.isEst())
        z[1]++;
      if (Filter.OFFEN.passt(k))
        z[2]++;
      if (Filter.OHNE_POSTEN.passt(k))
        z[3]++;
      if (k.isGeloescht())
        z[4]++;
      zaehle(k.getKinder(), z);
    }
  }

  private static void sammle(List<KategorieKnoten> knoten, List<KategorieKnoten> liste)
  {
    for (KategorieKnoten k : knoten)
    {
      if (k.isEst())
        liste.add(k);
      sammle(k.getKinder(), liste);
    }
  }
}
