package hibiscus.steuer.store;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import hibiscus.steuer.model.Ansicht;
import hibiscus.steuer.model.Kat;
import hibiscus.steuer.model.KategorieKnoten;
import hibiscus.steuer.model.Posten;
import hibiscus.steuer.model.PostenStart;

/**
 * Test des Speichers gegen eine H2-Datenbank im Speicher und der Kategorie-Logik (Vererbung, Filter),
 * mit erfundenen Kategorien.
 */
public class SteuerSpeicherTest
{
  private static int fehler = 0;

  private static void pruefe(String was, boolean ok)
  {
    if (!ok)
    {
      ++fehler;
      System.out.println("FEHLER: " + was);
    }
  }

  private static void gleich(String was, Object erwartet, Object ist)
  {
    boolean ok = erwartet == null ? ist == null : erwartet.equals(ist);
    if (!ok)
    {
      ++fehler;
      System.out.println("FEHLER: " + was + " - erwartet <" + erwartet + ">, ist <" + ist + ">");
    }
  }

  /** Datenbankzugriff ueber JDBC wie im Plugin (Texte als Parameter, NULL als Types.NULL). */
  private static class Jdbc implements SqlZugriff
  {
    private final Connection conn;

    Jdbc(Connection conn)
    {
      this.conn = conn;
    }

    public void update(String sql, String... params) throws Exception
    {
      PreparedStatement ps = this.conn.prepareStatement(sql);
      try
      {
        setze(ps, params);
        ps.executeUpdate();
        this.conn.commit();
      }
      finally
      {
        ps.close();
      }
    }

    public List<Object[]> abfrage(String sql, String... params) throws Exception
    {
      PreparedStatement ps = this.conn.prepareStatement(sql);
      try
      {
        setze(ps, params);
        ResultSet rs = ps.executeQuery();
        ResultSetMetaData md = rs.getMetaData();
        List<Object[]> rows = new ArrayList<Object[]>();
        while (rs.next())
        {
          Object[] row = new Object[md.getColumnCount()];
          for (int i = 0; i < row.length; ++i)
            row[i] = rs.getObject(i + 1);
          rows.add(row);
        }
        return rows;
      }
      finally
      {
        ps.close();
      }
    }

    private void setze(PreparedStatement ps, String[] params) throws Exception
    {
      for (int i = 0; i < params.length; ++i)
      {
        if (params[i] == null)
          ps.setNull(i + 1, Types.NULL);
        else
          ps.setObject(i + 1, params[i]);
      }
    }
  }

  private static KategorieKnoten suche(List<KategorieKnoten> wurzeln, int id)
  {
    for (KategorieKnoten k : wurzeln)
    {
      if (k.getId() == id)
        return k;
      KategorieKnoten r = suche(k.getKinder(), id);
      if (r != null)
        return r;
    }
    return null;
  }

  private static Posten postenMitName(List<Posten> liste, String name)
  {
    for (Posten p : liste)
    {
      if (p.getName().equals(name))
        return p;
    }
    return null;
  }

  private static List<Kat> grundliste()
  {
    List<Kat> l = new ArrayList<Kat>();
    l.add(new Kat(1, "Wohnen Beispiel", null, 0));
    l.add(new Kat(2, "Nebenkosten", Integer.valueOf(1), 0));
    l.add(new Kat(3, "Reparaturen", Integer.valueOf(1), 0));
    l.add(new Kat(4, "Gesundheit Beispiel", null, 0));
    l.add(new Kat(5, "Arztkosten", Integer.valueOf(4), 0));
    l.add(new Kat(6, "Spenden Beispiel", null, 0));
    return l;
  }

  /**
   * @param args unbenutzt.
   * @throws Exception
   */
  public static void main(String[] args) throws Exception
  {
    Connection conn = DriverManager.getConnection("jdbc:h2:mem:steuertest;DB_CLOSE_DELAY=-1");
    conn.setAutoCommit(false);
    SteuerSpeicher s = new SteuerSpeicher(new Jdbc(conn));

    ////////////////////////////////////////////////////////////////////
    // Anlegen und Startliste
    s.anlegen();
    s.anlegen();
    List<Posten> posten = s.posten();
    gleich("Startliste wird genau einmal angelegt", Integer.valueOf(PostenStart.LISTE.length), Integer.valueOf(posten.size()));
    gleich("Reihenfolge der Startliste", PostenStart.LISTE[0][1], posten.get(0).getName());
    gleich("Rubrik der Startliste", PostenStart.LISTE[0][0], posten.get(0).getRubrik());
    pruefe("Startliste ohne leere Namen", postenMitName(posten, "") == null);
    pruefe("leerer Baum nach dem Anlegen", s.baum().isEmpty());

    ////////////////////////////////////////////////////////////////////
    // Erstes Einlesen
    EinleseErgebnis e1 = s.einlesen(grundliste());
    gleich("erstes Einlesen: neu", Integer.valueOf(6), Integer.valueOf(e1.getNeu()));
    gleich("erstes Einlesen: geaendert", Integer.valueOf(0), Integer.valueOf(e1.getGeaendert()));
    List<KategorieKnoten> baum = s.baum();
    gleich("drei Wurzeln", Integer.valueOf(3), Integer.valueOf(baum.size()));
    gleich("Wurzeln alphabetisch", "Gesundheit Beispiel", baum.get(0).getName());
    gleich("Wurzeln alphabetisch 2", "Spenden Beispiel", baum.get(1).getName());
    gleich("Wurzeln alphabetisch 3", "Wohnen Beispiel", baum.get(2).getName());
    KategorieKnoten wohnen = suche(baum, 1);
    gleich("Unterkategorien alphabetisch", "Nebenkosten", wohnen.getKinder().get(0).getName());
    gleich("Unterkategorien alphabetisch 2", "Reparaturen", wohnen.getKinder().get(1).getName());
    gleich("neue Kategorie ist offen und neu", "offen (neu)", wohnen.getStatus());
    pruefe("offene Kategorie zaehlt nicht", !wohnen.isEst());
    gleich("kein Posten", "", wohnen.getPosten());

    ////////////////////////////////////////////////////////////////////
    // Entscheidungen und Vererbung
    s.setzeEst(1, Boolean.TRUE);
    baum = s.baum();
    gleich("Oberkategorie ESt", "ESt", suche(baum, 1).getStatus());
    gleich("Unterkategorie erbt ESt", "ESt (geerbt)", suche(baum, 2).getStatus());
    pruefe("geerbte Entscheidung zaehlt", suche(baum, 2).isEst());

    s.setzeEst(3, Boolean.FALSE);
    baum = s.baum();
    gleich("Unterkategorie bewusst nicht", "nicht ESt", suche(baum, 3).getStatus());
    pruefe("bewusst nicht zaehlt nicht", !suche(baum, 3).isEst());
    gleich("Nachbar erbt weiter", "ESt (geerbt)", suche(baum, 2).getStatus());

    Posten nk = postenMitName(posten, "Nebenkosten und Hausgeld");
    pruefe("Posten der Startliste vorhanden", nk != null);
    s.weisePostenZu(Arrays.asList(Integer.valueOf(1)), nk.getId());
    baum = s.baum();
    gleich("Posten eigen", nk.getAnzeige(), suche(baum, 1).getPosten());
    gleich("Posten geerbt", nk.getAnzeige() + " (geerbt)", suche(baum, 2).getPosten());
    pruefe("Kategorie mit Posten nicht mehr offen", suche(baum, 1).getEstWirksam() != null);

    // Posten zuweisen setzt eine offene Kategorie auf ESt-wirksam
    Posten sp = postenMitName(posten, "Spenden und Mitgliedsbeitr\u00e4ge");
    s.weisePostenZu(Arrays.asList(Integer.valueOf(6)), sp.getId());
    baum = s.baum();
    gleich("Zuweisen markiert als ESt", "ESt", suche(baum, 6).getStatus());
    gleich("Spenden-Posten", sp.getAnzeige(), suche(baum, 6).getPosten());

    // bewusst "nicht ESt" bleibt ohne Zuweisung, mit Zuweisung wird es ESt
    s.weisePostenZu(Arrays.asList(Integer.valueOf(3)), nk.getId());
    baum = s.baum();
    gleich("Zuweisen hebt ein bewusstes Nein auf", "ESt", suche(baum, 3).getStatus());

    s.zuruecksetzen(Arrays.asList(Integer.valueOf(3)));
    baum = s.baum();
    gleich("Zuruecksetzen: erbt wieder", "ESt (geerbt)", suche(baum, 3).getStatus());
    gleich("Zuruecksetzen: Posten wieder geerbt", nk.getAnzeige() + " (geerbt)", suche(baum, 3).getPosten());

    List<KategorieKnoten> angehakt = Ansicht.angehakte(baum);
    gleich("angehakte Kategorien", Integer.valueOf(4), Integer.valueOf(angehakt.size()));

    ////////////////////////////////////////////////////////////////////
    // Zweites Einlesen: umbenannt, verschoben, weggefallen, neu
    List<Kat> zweite = new ArrayList<Kat>();
    zweite.add(new Kat(1, "Wohnen Beispiel", null, 0));
    zweite.add(new Kat(2, "Nebenkosten neu benannt", Integer.valueOf(1), 0));
    zweite.add(new Kat(3, "Reparaturen", Integer.valueOf(1), 0));
    zweite.add(new Kat(4, "Gesundheit Beispiel", null, 0));
    zweite.add(new Kat(5, "Arztkosten", Integer.valueOf(1), 0));
    zweite.add(new Kat(7, "Fahrtkosten Beispiel", null, 0));
    EinleseErgebnis e2 = s.einlesen(zweite);
    gleich("zweites Einlesen: neu", Integer.valueOf(1), Integer.valueOf(e2.getNeu()));
    gleich("zweites Einlesen: geaendert", Integer.valueOf(2), Integer.valueOf(e2.getGeaendert()));
    gleich("zweites Einlesen: geloescht", Integer.valueOf(1), Integer.valueOf(e2.getGeloescht()));
    gleich("zweites Einlesen: unveraendert", Integer.valueOf(3), Integer.valueOf(e2.getUnveraendert()));
    baum = s.baum();
    gleich("Umbenennen behaelt die Entscheidung", "Nebenkosten neu benannt", suche(baum, 2).getName());
    gleich("Umbenennen behaelt die Vererbung", "ESt (geerbt)", suche(baum, 2).getStatus());
    gleich("Verschoben: erbt jetzt von der neuen Oberkategorie", "ESt (geerbt)", suche(baum, 5).getStatus());
    pruefe("Verschoben: haengt unter der neuen Oberkategorie", suche(baum, 5).getEltern() == suche(baum, 1));
    gleich("neue Kategorie ist neu", "offen (neu)", suche(baum, 7).getStatus());
    KategorieKnoten weg = suche(baum, 6);
    pruefe("weggefallene Kategorie bleibt erhalten", weg != null);
    pruefe("weggefallene Kategorie ist markiert", weg.isGeloescht());
    pruefe("weggefallene Kategorie behaelt ihre Entscheidung", weg.isEst());
    pruefe("weggefallene Wurzeln stehen am Ende", baum.get(baum.size() - 1).getId() == 6);
    pruefe("Status nennt den Wegfall", weg.getStatus().contains("nicht mehr in Hibiscus"));

    // drittes Einlesen mit denselben Daten: "neu" ist wieder weg, nichts aendert sich
    EinleseErgebnis e3 = s.einlesen(zweite);
    gleich("drittes Einlesen: neu", Integer.valueOf(0), Integer.valueOf(e3.getNeu()));
    gleich("drittes Einlesen: geaendert", Integer.valueOf(0), Integer.valueOf(e3.getGeaendert()));
    gleich("drittes Einlesen: geloescht nicht doppelt gezaehlt", Integer.valueOf(0), Integer.valueOf(e3.getGeloescht()));
    gleich("drittes Einlesen: unveraendert", Integer.valueOf(6), Integer.valueOf(e3.getUnveraendert()));
    baum = s.baum();
    gleich("nicht mehr neu, aber noch offen", "offen", suche(baum, 7).getStatus());

    // Kategorie taucht wieder auf
    zweite.add(new Kat(6, "Spenden Beispiel", null, 0));
    EinleseErgebnis e4 = s.einlesen(zweite);
    gleich("viertes Einlesen: wieder da", Integer.valueOf(1), Integer.valueOf(e4.getWiederDa()));
    baum = s.baum();
    pruefe("wieder da: nicht mehr markiert", !suche(baum, 6).isGeloescht());
    pruefe("wieder da: Entscheidung noch da", suche(baum, 6).isEst());

    ////////////////////////////////////////////////////////////////////
    // Filter und Suche
    List<KategorieKnoten> offen = Ansicht.filtern(baum, null, Ansicht.Filter.OFFEN);
    gleich("Filter offen", Integer.valueOf(2), Integer.valueOf(offen.size()));
    gleich("Filter offen: erste Kategorie", "Fahrtkosten Beispiel", offen.get(0).getName());
    gleich("Filter offen: zweite Kategorie", "Gesundheit Beispiel", offen.get(1).getName());

    List<KategorieKnoten> treffer = Ansicht.filtern(baum, "neben", null);
    gleich("Suche zeigt den Weg zum Treffer", Integer.valueOf(1), Integer.valueOf(treffer.size()));
    gleich("Suche: Wurzel", "Wohnen Beispiel", treffer.get(0).getName());
    gleich("Suche: Treffer unter der Wurzel", Integer.valueOf(1), Integer.valueOf(treffer.get(0).getKinder().size()));
    gleich("Suche: Treffer", "Nebenkosten neu benannt", treffer.get(0).getKinder().get(0).getName());
    gleich("Suche ignoriert Gross- und Kleinschreibung", Integer.valueOf(1),
        Integer.valueOf(Ansicht.filtern(baum, "SPENDEN", null).size()));
    gleich("Suche ohne Treffer", Integer.valueOf(0), Integer.valueOf(Ansicht.filtern(baum, "gibt es nicht", null).size()));
    gleich("Filter ohne Suche und Zustand: alles", Integer.valueOf(4), Integer.valueOf(Ansicht.filtern(baum, "", Ansicht.Filter.ALLE).size()));
    pruefe("Filter veraendert den Baum nicht", suche(baum, 1).getKinder().size() == 3);
    gleich("Filter ESt ohne Posten", Integer.valueOf(0), Integer.valueOf(Ansicht.filtern(baum, null, Ansicht.Filter.OHNE_POSTEN).size()));
    s.setzeEst(7, Boolean.TRUE);
    baum = s.baum();
    List<KategorieKnoten> ohne = Ansicht.filtern(baum, null, Ansicht.Filter.OHNE_POSTEN);
    gleich("ESt ohne Posten wird gefunden", Integer.valueOf(1), Integer.valueOf(ohne.size()));
    gleich("ESt ohne Posten: Kategorie", "Fahrtkosten Beispiel", ohne.get(0).getName());

    int[] z = Ansicht.zaehle(baum);
    gleich("Zaehler alle", Integer.valueOf(7), Integer.valueOf(z[0]));
    gleich("Zaehler ESt", Integer.valueOf(6), Integer.valueOf(z[1]));
    gleich("Zaehler offen", Integer.valueOf(1), Integer.valueOf(z[2]));
    gleich("Zaehler ESt ohne Posten", Integer.valueOf(1), Integer.valueOf(z[3]));
    gleich("Zaehler nicht mehr in Hibiscus", Integer.valueOf(0), Integer.valueOf(z[4]));

    ////////////////////////////////////////////////////////////////////
    // Posten verwalten
    Posten neu = s.postenNeu("Eigene Rubrik", "Mein Posten");
    gleich("neuer Posten steht am Ende", "Mein Posten", s.posten().get(s.posten().size() - 1).getName());
    s.postenAendern(neu.getId(), "Andere Rubrik", "Umbenannt");
    gleich("Posten umbenannt", "Andere Rubrik: Umbenannt", s.posten().get(s.posten().size() - 1).getAnzeige());
    boolean abgelehnt = false;
    try
    {
      s.postenNeu("x", "  ");
    }
    catch (IllegalArgumentException ex)
    {
      abgelehnt = true;
    }
    pruefe("Posten ohne Namen wird abgelehnt", abgelehnt);

    s.weisePostenZu(Arrays.asList(Integer.valueOf(7)), neu.getId());
    int betroffen = s.postenLoeschen(neu.getId());
    gleich("Loeschen meldet betroffene Kategorien", Integer.valueOf(1), Integer.valueOf(betroffen));
    baum = s.baum();
    gleich("nach dem Loeschen kein Posten mehr", "", suche(baum, 7).getPosten());
    pruefe("Entscheidung bleibt nach dem Loeschen des Postens", suche(baum, 7).isEst());
    gleich("Postenliste nach dem Loeschen", Integer.valueOf(PostenStart.LISTE.length), Integer.valueOf(s.posten().size()));

    ////////////////////////////////////////////////////////////////////
    // Schleife in den Daten (darf nichts haengen oder abstuerzen)
    s.einlesen(Arrays.asList(new Kat(10, "Schleife A", Integer.valueOf(11), 0), new Kat(11, "Schleife B", Integer.valueOf(10), 0)));
    baum = s.baum();
    pruefe("Schleife: beide Knoten sind im Baum", suche(baum, 10) != null && suche(baum, 11) != null);

    // Erneutes Anlegen auf vorhandener Datenbank loescht nichts
    s.anlegen();
    pruefe("Anlegen auf vorhandener Datenbank behaelt die Daten", suche(s.baum(), 6) != null);

    conn.close();
    if (fehler > 0)
    {
      System.out.println(fehler + " Fehler");
      System.exit(1);
    }
    System.out.println("SteuerSpeicherTest: alles in Ordnung");
  }
}
