package hibiscus.steuer.store;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import hibiscus.steuer.model.Kat;
import hibiscus.steuer.model.KategorieKnoten;
import hibiscus.steuer.model.Posten;
import hibiscus.steuer.model.PostenStart;

/**
 * Speichert die Entscheidungen des Benutzers in zwei eigenen Tabellen der Hibiscus-Datenbank (Namensanfang
 * "hibsteuer_"); keine Tabelle von Hibiscus wird angefasst.
 *
 * - hibsteuer_posten: die Steuerposten (Rubrik, Name, Reihenfolge).
 * - hibsteuer_kategorie: eine Zeile je Kategorie aus Hibiscus mit Name, Oberkategorie, der eigenen Entscheidung
 *   (est: J ja, N nein, leer keine) und dem eigenen Posten. Der Schluessel ist die Kennung der Kategorie in
 *   Hibiscus, so bleiben Entscheidungen beim Umbenennen und Verschieben erhalten.
 *
 * Beim Einlesen wird nichts geloescht: Kategorien, die in Hibiscus fehlen, werden nur markiert, damit eine
 * Entscheidung nicht unbemerkt verschwindet.
 */
public class SteuerSpeicher
{
  private final static String ZEIT = "yyyy-MM-dd HH:mm:ss";

  private final SqlZugriff sql;

  /**
   * @param sql der Datenbankzugriff.
   */
  public SteuerSpeicher(SqlZugriff sql)
  {
    this.sql = sql;
  }

  /**
   * Legt die Tabellen an, falls sie fehlen, und f\u00fcllt beim allerersten Mal die Startliste der Posten ein.
   * Kann beliebig oft aufgerufen werden.
   * @throws Exception
   */
  public void anlegen() throws Exception
  {
    this.sql.update("create table if not exists hibsteuer_posten ("
        + "id varchar(36) not null, "
        + "rubrik varchar(100) not null, "
        + "name varchar(150) not null, "
        + "sort int not null, "
        + "primary key (id))");

    this.sql.update("create table if not exists hibsteuer_kategorie ("
        + "kat_id int not null, "
        + "name varchar(255) not null, "
        + "eltern_id int, "
        + "typ int not null, "
        + "est varchar(1), "
        + "posten_id varchar(36), "
        + "neu int not null, "
        + "geloescht int not null, "
        + "erfasst varchar(19) not null, "
        + "primary key (kat_id))");

    List<Object[]> leer = this.sql.abfrage("select count(*) from hibsteuer_posten");
    if (zahl(leer.get(0)[0]) == 0)
    {
      for (int i = 0; i < PostenStart.LISTE.length; ++i)
        postenAnlegen(PostenStart.LISTE[i][0], PostenStart.LISTE[i][1], i + 1);
    }
  }

  ////////////////////////////////////////////////////////////////////////
  // Posten

  /**
   * @return alle Posten in der Anzeigereihenfolge.
   * @throws Exception
   */
  public List<Posten> posten() throws Exception
  {
    List<Posten> liste = new ArrayList<Posten>();
    for (Object[] r : this.sql.abfrage("select id, rubrik, name from hibsteuer_posten order by sort, rubrik, name"))
      liste.add(new Posten(String.valueOf(r[0]), String.valueOf(r[1]), String.valueOf(r[2])));
    return liste;
  }

  /**
   * Legt einen neuen Posten ans Ende der Liste.
   * @param rubrik die Rubrik; leer ist erlaubt.
   * @param name der Name; darf nicht leer sein.
   * @return der neue Posten.
   * @throws Exception
   */
  public Posten postenNeu(String rubrik, String name) throws Exception
  {
    List<Object[]> max = this.sql.abfrage("select max(sort) from hibsteuer_posten");
    int sort = max.isEmpty() || max.get(0)[0] == null ? 1 : zahl(max.get(0)[0]) + 1;
    return postenAnlegen(rubrik, name, sort);
  }

  private Posten postenAnlegen(String rubrik, String name, int sort) throws Exception
  {
    String n = name == null ? "" : name.trim();
    if (n.length() == 0)
      throw new IllegalArgumentException("Der Posten braucht einen Namen.");
    String r = rubrik == null ? "" : rubrik.trim();
    String id = UUID.randomUUID().toString();
    this.sql.update("insert into hibsteuer_posten (id, rubrik, name, sort) values (?, ?, ?, cast(? as int))",
        id, r, n, String.valueOf(sort));
    return new Posten(id, r, n);
  }

  /**
   * \u00c4ndert Rubrik und Name eines Postens.
   * @param id die Kennung.
   * @param rubrik die neue Rubrik.
   * @param name der neue Name; darf nicht leer sein.
   * @throws Exception
   */
  public void postenAendern(String id, String rubrik, String name) throws Exception
  {
    String n = name == null ? "" : name.trim();
    if (n.length() == 0)
      throw new IllegalArgumentException("Der Posten braucht einen Namen.");
    this.sql.update("update hibsteuer_posten set rubrik = ?, name = ? where id = ?",
        rubrik == null ? "" : rubrik.trim(), n, id);
  }

  /**
   * L\u00f6scht einen Posten. Kategorien, die ihn hatten, haben danach keinen Posten mehr (ihre Entscheidung
   * ESt ja/nein bleibt).
   * @param id die Kennung.
   * @return die Zahl der Kategorien, die den Posten hatten.
   * @throws Exception
   */
  public int postenLoeschen(String id) throws Exception
  {
    int betroffen = zahl(this.sql.abfrage("select count(*) from hibsteuer_kategorie where posten_id = ?", id).get(0)[0]);
    this.sql.update("update hibsteuer_kategorie set posten_id = null where posten_id = ?", id);
    this.sql.update("delete from hibsteuer_posten where id = ?", id);
    return betroffen;
  }

  ////////////////////////////////////////////////////////////////////////
  // Kategorien

  /**
   * Gleicht die gespeicherten Kategorien mit denen aus Hibiscus ab. Neue werden angelegt (offen und als neu
   * markiert), umbenannte oder verschobene aktualisiert, fehlende als "nicht mehr in Hibiscus" markiert. Die
   * Entscheidungen des Benutzers bleiben in jedem Fall erhalten.
   * @param aktuell die Kategorien, wie Hibiscus sie jetzt liefert.
   * @return die Z\u00e4hlung der \u00c4nderungen.
   * @throws Exception
   */
  public EinleseErgebnis einlesen(List<Kat> aktuell) throws Exception
  {
    EinleseErgebnis erg = new EinleseErgebnis();
    String jetzt = new SimpleDateFormat(ZEIT).format(new Date());

    Map<Integer, Object[]> alt = new HashMap<Integer, Object[]>();
    for (Object[] r : this.sql.abfrage("select kat_id, name, eltern_id, typ, geloescht from hibsteuer_kategorie"))
      alt.put(Integer.valueOf(zahl(r[0])), r);

    // "neu" bedeutet: seit dem letzten Einlesen dazugekommen
    this.sql.update("update hibsteuer_kategorie set neu = 0 where neu <> 0");

    Map<Integer, Boolean> gesehen = new HashMap<Integer, Boolean>();
    for (Kat k : aktuell)
    {
      Integer id = Integer.valueOf(k.getId());
      gesehen.put(id, Boolean.TRUE);
      Object[] a = alt.get(id);
      String eltern = k.getElternId() == null ? null : String.valueOf(k.getElternId());
      if (a == null)
      {
        this.sql.update("insert into hibsteuer_kategorie (kat_id, name, eltern_id, typ, est, posten_id, neu, geloescht, erfasst) "
            + "values (cast(? as int), ?, cast(? as int), cast(? as int), null, null, 1, 0, ?)",
            String.valueOf(k.getId()), k.getName(), eltern, String.valueOf(k.getTyp()), jetzt);
        erg.neuErhoehen();
        continue;
      }
      boolean warGeloescht = zahl(a[4]) != 0;
      boolean gleich = k.getName().equals(String.valueOf(a[1]))
          && same(eltern, a[2])
          && k.getTyp() == zahl(a[3]);
      if (gleich && !warGeloescht)
      {
        erg.unveraendertErhoehen();
        continue;
      }
      this.sql.update("update hibsteuer_kategorie set name = ?, eltern_id = cast(? as int), typ = cast(? as int), geloescht = 0 "
          + "where kat_id = cast(? as int)", k.getName(), eltern, String.valueOf(k.getTyp()), String.valueOf(k.getId()));
      if (warGeloescht)
        erg.wiederDaErhoehen();
      else
        erg.geaendertErhoehen();
    }

    for (Map.Entry<Integer, Object[]> e : alt.entrySet())
    {
      if (gesehen.containsKey(e.getKey()) || zahl(e.getValue()[4]) != 0)
        continue;
      this.sql.update("update hibsteuer_kategorie set geloescht = 1 where kat_id = cast(? as int)", String.valueOf(e.getKey()));
      erg.geloeschtErhoehen();
    }
    return erg;
  }

  /**
   * Baut den Kategoriebaum aus den gespeicherten Kategorien, mit den Entscheidungen und Postenzuordnungen und
   * den geerbten Werten. Unterkategorien stehen alphabetisch; Wurzeln, die es in Hibiscus nicht mehr gibt, am Ende.
   * @return die Wurzeln des Baums.
   * @throws Exception
   */
  public List<KategorieKnoten> baum() throws Exception
  {
    Map<String, Posten> posten = new HashMap<String, Posten>();
    for (Posten p : posten())
      posten.put(p.getId(), p);

    Map<Integer, KategorieKnoten> knoten = new LinkedHashMap<Integer, KategorieKnoten>();
    for (Object[] r : this.sql.abfrage("select kat_id, name, eltern_id, typ, est, posten_id, neu, geloescht from hibsteuer_kategorie"))
    {
      Integer eltern = r[2] == null ? null : Integer.valueOf(zahl(r[2]));
      KategorieKnoten k = new KategorieKnoten(zahl(r[0]), String.valueOf(r[1]), eltern, zahl(r[3]));
      String est = r[4] == null ? null : String.valueOf(r[4]);
      k.setEstEigen("J".equals(est) ? Boolean.TRUE : "N".equals(est) ? Boolean.FALSE : null);
      k.setPostenEigen(r[5] == null ? null : posten.get(String.valueOf(r[5])));
      k.setNeu(zahl(r[6]) != 0);
      k.setGeloescht(zahl(r[7]) != 0);
      knoten.put(Integer.valueOf(k.getId()), k);
    }

    List<KategorieKnoten> wurzeln = new ArrayList<KategorieKnoten>();
    for (KategorieKnoten k : knoten.values())
    {
      KategorieKnoten eltern = k.getElternId() == null ? null : knoten.get(k.getElternId());
      if (eltern == null || eltern == k || istVorfahre(k, eltern))
        wurzeln.add(k);
      else
        eltern.add(k);
    }

    Comparator<KategorieKnoten> nachName = new Comparator<KategorieKnoten>()
    {
      public int compare(KategorieKnoten a, KategorieKnoten b)
      {
        int c = a.getName().compareToIgnoreCase(b.getName());
        return c != 0 ? c : a.getId() - b.getId();
      }
    };
    for (KategorieKnoten k : knoten.values())
      Collections.sort(k.getKinder(), nachName);
    Collections.sort(wurzeln, new Comparator<KategorieKnoten>()
    {
      public int compare(KategorieKnoten a, KategorieKnoten b)
      {
        if (a.isGeloescht() != b.isGeloescht())
          return a.isGeloescht() ? 1 : -1;
        int c = a.getName().compareToIgnoreCase(b.getName());
        return c != 0 ? c : a.getId() - b.getId();
      }
    });
    for (KategorieKnoten w : wurzeln)
      w.berechne();
    return wurzeln;
  }

  /**
   * Pr\u00fcft, ob "kandidat" \u00fcber seine Oberkategorien wieder zu "k" f\u00fchrt (Schleife in den Daten).
   */
  private boolean istVorfahre(KategorieKnoten k, KategorieKnoten kandidat)
  {
    KategorieKnoten x = kandidat;
    for (int i = 0; i < 1000 && x != null; ++i)
    {
      if (x == k)
        return true;
      x = x.getEltern();
    }
    return false;
  }

  /**
   * Setzt die eigene Entscheidung einer Kategorie.
   * @param katId die Kennung der Kategorie in Hibiscus.
   * @param est TRUE ESt-wirksam, FALSE bewusst nicht, null zur\u00fcck auf "erbt oder offen".
   * @throws Exception
   */
  public void setzeEst(int katId, Boolean est) throws Exception
  {
    this.sql.update("update hibsteuer_kategorie set est = ? where kat_id = cast(? as int)",
        est == null ? null : (est.booleanValue() ? "J" : "N"), String.valueOf(katId));
  }

  /**
   * Ordnet Kategorien einen Posten zu. Kategorien, die dadurch nicht schon als ESt-wirksam gelten, werden
   * zugleich als ESt-wirksam markiert (wer einen Posten zuweist, will die Kategorie ja z\u00e4hlen).
   * @param katIds die Kennungen der Kategorien in Hibiscus.
   * @param postenId die Kennung des Postens; null nimmt den eigenen Posten weg.
   * @throws Exception
   */
  public void weisePostenZu(Collection<Integer> katIds, String postenId) throws Exception
  {
    Map<Integer, KategorieKnoten> alle = alleKnoten(baum());
    for (Integer id : katIds)
    {
      this.sql.update("update hibsteuer_kategorie set posten_id = ? where kat_id = cast(? as int)", postenId, String.valueOf(id));
      KategorieKnoten k = alle.get(id);
      if (postenId != null && (k == null || !k.isEst()))
        this.sql.update("update hibsteuer_kategorie set est = 'J' where kat_id = cast(? as int)", String.valueOf(id));
    }
  }

  /**
   * Nimmt eigene Entscheidung und eigenen Posten weg; die Kategorie erbt dann wieder von oben oder ist offen.
   * @param katIds die Kennungen der Kategorien in Hibiscus.
   * @throws Exception
   */
  public void zuruecksetzen(Collection<Integer> katIds) throws Exception
  {
    for (Integer id : katIds)
      this.sql.update("update hibsteuer_kategorie set est = null, posten_id = null where kat_id = cast(? as int)", String.valueOf(id));
  }

  /**
   * Liest die Kategorien \u00fcber die Quelle und gleicht sie ab.
   * @param quelle woher die Kategorien kommen.
   * @return die Z\u00e4hlung der \u00c4nderungen.
   * @throws Exception
   */
  public EinleseErgebnis einlesen(KategorieQuelle quelle) throws Exception
  {
    return einlesen(quelle.lesen());
  }

  private static Map<Integer, KategorieKnoten> alleKnoten(List<KategorieKnoten> wurzeln)
  {
    Map<Integer, KategorieKnoten> map = new HashMap<Integer, KategorieKnoten>();
    sammeln(wurzeln, map);
    return map;
  }

  private static void sammeln(List<KategorieKnoten> knoten, Map<Integer, KategorieKnoten> map)
  {
    for (KategorieKnoten k : knoten)
    {
      map.put(Integer.valueOf(k.getId()), k);
      sammeln(k.getKinder(), map);
    }
  }

  private static boolean same(String eltern, Object gespeichert)
  {
    if (eltern == null)
      return gespeichert == null;
    return gespeichert != null && eltern.equals(String.valueOf(zahl(gespeichert)));
  }

  private static int zahl(Object o)
  {
    if (o instanceof Number)
      return ((Number) o).intValue();
    return Integer.parseInt(String.valueOf(o).trim());
  }
}
