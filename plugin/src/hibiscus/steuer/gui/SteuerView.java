package hibiscus.steuer.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Listener;

import de.willuhn.jameica.gui.AbstractView;
import de.willuhn.jameica.gui.Action;
import de.willuhn.jameica.gui.GUI;
import de.willuhn.jameica.gui.input.LabelInput;
import de.willuhn.jameica.gui.input.SelectInput;
import de.willuhn.jameica.gui.input.TextInput;
import de.willuhn.jameica.gui.parts.ButtonArea;
import de.willuhn.jameica.gui.util.Container;
import de.willuhn.jameica.gui.util.SimpleContainer;
import de.willuhn.jameica.messaging.StatusBarMessage;
import de.willuhn.jameica.system.Application;
import de.willuhn.jameica.system.OperationCanceledException;
import de.willuhn.logging.Logger;
import de.willuhn.util.ApplicationException;
import hibiscus.steuer.SteuerPlugin;
import hibiscus.steuer.model.Ansicht;
import hibiscus.steuer.model.KategorieKnoten;
import hibiscus.steuer.model.Posten;
import hibiscus.steuer.store.EinleseErgebnis;
import hibiscus.steuer.store.HibiscusKategorien;
import hibiscus.steuer.store.HibiscusSql;
import hibiscus.steuer.store.SteuerSpeicher;

/**
 * Die Seite des Steuer-Plugins: der Kategoriebaum aus Hibiscus mit Haken "ESt-wirksam" und Posten je Kategorie.
 * Der Baum wird nicht im Plugin gepflegt, sondern bei Bedarf aus Hibiscus eingelesen (Knopf). Im Plugin steht
 * nur, was der Benutzer zu jeder Kategorie entschieden hat.
 */
public class SteuerView extends AbstractView
{
  private SteuerSpeicher speicher = null;
  private KategorieBaum baum = null;
  private TextInput suche = null;
  private SelectInput filter = null;
  private SelectInput postenAuswahl = null;
  private TextInput neuRubrik = null;
  private TextInput neuName = null;
  private LabelInput zaehler = null;
  private LabelInput meldung = null;

  /** Der vollstaendige Baum, wie er gespeichert ist. */
  private List<KategorieKnoten> wurzeln = new ArrayList<KategorieKnoten>();

  /**
   * @see de.willuhn.jameica.gui.AbstractView#bind()
   */
  public void bind() throws Exception
  {
    GUI.getView().setTitle("Steuer: Kategorien");

    this.speicher = new SteuerSpeicher(new HibiscusSql());
    try
    {
      this.speicher.anlegen();
    }
    catch (Exception e)
    {
      Logger.error("hibiscus.steuer: unable to create tables", e);
      throw new ApplicationException("Die Tabellen des Steuer-Plugins konnten nicht angelegt werden: " + e.getMessage());
    }

    Container c = new SimpleContainer(getParent(), true);
    c.addText("Hier legst du fest, welche Kategorien aus Hibiscus f\u00fcr die Einkommensteuer z\u00e4hlen (Haken) und zu welchem Posten "
        + "sie geh\u00f6ren. Der Kategoriebaum bleibt in Hibiscus; hier wird er nur gelesen. Das Plugin \u00e4ndert keine Buchungen "
        + "und ist keine Steuerberatung.", true);

    this.suche = new TextInput("", 100);
    c.addLabelPair("Suche im Namen", this.suche);
    HilfeButton.setze(this.suche.getControl(), "Zeigt nur Kategorien, deren Name den Text enth\u00e4lt. Wirkt sofort beim Tippen.");
    this.filter = new SelectInput(Ansicht.Filter.values(), Ansicht.Filter.ALLE);
    c.addLabelPair("Anzeigen", this.filter);
    HilfeButton.setze(this.filter.getControl(), "Zeigt alle Kategorien oder nur eine Auswahl: ESt-wirksam, noch offen, ESt-wirksam ohne Posten oder nicht mehr in Hibiscus.");
    this.zaehler = new LabelInput("");
    c.addLabelPair("\u00dcbersicht", this.zaehler);

    ButtonArea oben = new ButtonArea();
    oben.addButton(new HilfeButton("Kategorien neu einlesen",
        "Liest den Kategoriebaum aus Hibiscus neu. Neue Kategorien erscheinen als offen, weggefallene bleiben mit Vermerk stehen, deine Entscheidungen bleiben.", new Action()
    {
      public void handleAction(Object context) throws ApplicationException
      {
        einlesen();
      }
    }, null, false, "view-refresh.png"));
    c.addButtonArea(oben);

    this.baum = new KategorieBaum(new KategorieBaum.HakenListener()
    {
      public void geaendert(KategorieKnoten k, boolean angehakt)
      {
        hakenGeaendert(k, angehakt);
      }
    });
    c.addPart(this.baum);

    this.postenAuswahl = new SelectInput(this.speicher.posten(), null);
    this.postenAuswahl.setAttribute("anzeige");
    this.postenAuswahl.setPleaseChoose("Posten w\u00e4hlen ...");
    c.addLabelPair("Posten f\u00fcr die markierten Kategorien", this.postenAuswahl);
    HilfeButton.setze(this.postenAuswahl.getControl(), "Der Posten, den \"Posten zuweisen\" den markierten Kategorien gibt.");

    // Neue Posten lassen sich auch ohne Dialog anlegen (der Dialog "Posten verwalten" dient zum Umbenennen und Loeschen).
    this.neuRubrik = new TextInput("", 100);
    c.addLabelPair("Neuer Posten: Rubrik", this.neuRubrik);
    HilfeButton.setze(this.neuRubrik.getControl(), "Die \u00dcberschrift, unter der der neue Posten steht, zum Beispiel \"Spenden\". Leer: \"Eigene Rubrik\".");
    this.neuName = new TextInput("", 100);
    c.addLabelPair("Neuer Posten: Name", this.neuName);
    HilfeButton.setze(this.neuName.getControl(), "Der Name des neuen Postens, so wie die Zeile in deiner Steuersoftware hei\u00dft. \"Posten anlegen\" legt ihn an.");

    ButtonArea unten = new ButtonArea();
    unten.addButton(new HilfeButton("Posten zuweisen",
        "Weist den gew\u00e4hlten Posten allen markierten Kategorien zu und setzt sie auf ESt-wirksam. Die Zeile markieren, nicht den Haken.", new Action()
    {
      public void handleAction(Object context) throws ApplicationException
      {
        zuweisen();
      }
    }, null, true, "go-next.png"));
    unten.addButton(new HilfeButton("Als nicht ESt markieren",
        "Markiert die markierten Kategorien bewusst als nicht ESt-wirksam. Die Zeile markieren, nicht den Haken.", new Action()
    {
      public void handleAction(Object context) throws ApplicationException
      {
        nichtEst();
      }
    }, null, false, "edit-delete.png"));
    unten.addButton(new HilfeButton("Zur\u00fccksetzen",
        "Nimmt bei den markierten Kategorien die eigene Entscheidung und den eigenen Posten weg; sie erben dann wieder von oben oder sind offen.", new Action()
    {
      public void handleAction(Object context) throws ApplicationException
      {
        zuruecksetzen();
      }
    }, null, false, "edit-undo.png"));
    unten.addButton(new HilfeButton("Posten anlegen",
        "Legt aus Rubrik und Name der Felder dar\u00fcber einen neuen Posten an und w\u00e4hlt ihn gleich aus. Er steht dann auch in der Liste zum Zuweisen.", new Action()
    {
      public void handleAction(Object context) throws ApplicationException
      {
        postenAnlegen();
      }
    }, null, false, "document-new.png"));
    unten.addButton(new HilfeButton("Posten verwalten ...",
        "\u00d6ffnet die Liste der Posten: neue anlegen, umbenennen oder l\u00f6schen.", new Action()
    {
      public void handleAction(Object context) throws ApplicationException
      {
        postenVerwalten();
      }
    }, null, false, "document-properties.png"));
    c.addButtonArea(unten);

    this.meldung = new LabelInput("Version " + version());
    c.addLabelPair("Stand", this.meldung);

    // Suche und Filter wirken sofort
    Listener neuAnzeigen = new Listener()
    {
      public void handleEvent(Event event)
      {
        zeigeAn();
      }
    };
    Control sc = this.suche.getControl();
    if (sc != null)
      sc.addListener(SWT.Modify, neuAnzeigen);
    Control fc = this.filter.getControl();
    if (fc != null)
      fc.addListener(SWT.Selection, neuAnzeigen);

    try
    {
      laden();
      if (this.wurzeln.isEmpty())
      {
        // erster Start: einmal von Hibiscus lesen
        EinleseErgebnis erg = this.speicher.einlesen(new HibiscusKategorien());
        laden();
        setMeldung(erg.getMeldung());
      }
    }
    catch (Exception e)
    {
      Logger.error("hibiscus.steuer: unable to load categories", e);
      fehler("Die Kategorien konnten nicht gelesen werden: " + e.getMessage());
    }
  }

  /**
   * Liest den gespeicherten Baum neu und zeigt ihn an.
   */
  private void laden() throws Exception
  {
    this.wurzeln = this.speicher.baum();
    zeigeAn();
  }

  /**
   * Zeigt den Baum nach Suche und Filter an und aktualisiert die Zaehlung.
   */
  private void zeigeAn()
  {
    if (this.baum == null)
      return;
    String text = this.suche == null || this.suche.getValue() == null ? "" : String.valueOf(this.suche.getValue());
    Ansicht.Filter f = this.filter == null || !(this.filter.getValue() instanceof Ansicht.Filter)
        ? Ansicht.Filter.ALLE : (Ansicht.Filter) this.filter.getValue();
    List<KategorieKnoten> sicht = Ansicht.filtern(this.wurzeln, text, f);
    this.baum.zeige(sicht, Ansicht.angehakte(sicht));
    zaehlen();
  }

  private void zaehlen()
  {
    int[] z = Ansicht.zaehle(this.wurzeln);
    StringBuilder sb = new StringBuilder();
    sb.append(z[0]).append(" Kategorien, ").append(z[1]).append(" ESt-wirksam, ").append(z[2]).append(" noch offen");
    if (z[3] > 0)
      sb.append(", ").append(z[3]).append(" ESt-wirksam ohne Posten");
    if (z[4] > 0)
      sb.append(", ").append(z[4]).append(" nicht mehr in Hibiscus");
    this.zaehler.setValue(sb.toString());
  }

  /**
   * Nach einer Aenderung: neu aus der Datenbank lesen und die angezeigten Zeilen an Ort und Stelle aktualisieren.
   */
  private void aktualisieren() throws Exception
  {
    this.wurzeln = this.speicher.baum();
    Map<Integer, KategorieKnoten> alle = new HashMap<Integer, KategorieKnoten>();
    sammeln(this.wurzeln, alle);
    this.baum.aktualisiere(alle);
    zaehlen();
  }

  private static void sammeln(List<KategorieKnoten> knoten, Map<Integer, KategorieKnoten> alle)
  {
    for (KategorieKnoten k : knoten)
    {
      alle.put(Integer.valueOf(k.getId()), k);
      sammeln(k.getKinder(), alle);
    }
  }

  private void einlesen() throws ApplicationException
  {
    try
    {
      EinleseErgebnis erg = this.speicher.einlesen(new HibiscusKategorien());
      laden();
      setMeldung(erg.getMeldung());
    }
    catch (Exception e)
    {
      Logger.error("hibiscus.steuer: unable to read categories", e);
      throw new ApplicationException("Die Kategorien konnten nicht gelesen werden: " + e.getMessage());
    }
  }

  private void hakenGeaendert(KategorieKnoten k, boolean angehakt)
  {
    try
    {
      this.speicher.setzeEst(k.getId(), Boolean.valueOf(angehakt));
      aktualisieren();
    }
    catch (Exception e)
    {
      Logger.error("hibiscus.steuer: unable to save checkbox", e);
      fehler("Der Haken konnte nicht gespeichert werden: " + e.getMessage());
      try
      {
        laden();
      }
      catch (Exception e2)
      {
        Logger.error("hibiscus.steuer: unable to reload", e2);
      }
    }
  }

  private List<Integer> markierteIds() throws ApplicationException
  {
    List<KategorieKnoten> sel = this.baum.markierte();
    if (sel.isEmpty())
      throw new ApplicationException("Bitte erst eine oder mehrere Kategorien im Baum markieren (nicht den Haken, die Zeile).");
    List<Integer> ids = new ArrayList<Integer>();
    for (KategorieKnoten k : sel)
      ids.add(Integer.valueOf(k.getId()));
    return ids;
  }

  private void zuweisen() throws ApplicationException
  {
    List<Integer> ids = markierteIds();
    Object gewaehlt = this.postenAuswahl.getValue();
    if (!(gewaehlt instanceof Posten))
      throw new ApplicationException("Bitte erst einen Posten w\u00e4hlen.");
    Posten p = (Posten) gewaehlt;
    try
    {
      this.speicher.weisePostenZu(ids, p.getId());
      aktualisieren();
      setMeldung(ids.size() + " Kategorie(n) dem Posten \"" + p.getAnzeige() + "\" zugeordnet und als ESt-wirksam markiert.");
    }
    catch (Exception e)
    {
      Logger.error("hibiscus.steuer: unable to assign item", e);
      throw new ApplicationException("Die Zuordnung konnte nicht gespeichert werden: " + e.getMessage());
    }
  }

  private void nichtEst() throws ApplicationException
  {
    List<Integer> ids = markierteIds();
    try
    {
      for (Integer id : ids)
        this.speicher.setzeEst(id.intValue(), Boolean.FALSE);
      aktualisieren();
      setMeldung(ids.size() + " Kategorie(n) als nicht ESt-wirksam markiert.");
    }
    catch (Exception e)
    {
      Logger.error("hibiscus.steuer: unable to save decision", e);
      throw new ApplicationException("Die Entscheidung konnte nicht gespeichert werden: " + e.getMessage());
    }
  }

  private void zuruecksetzen() throws ApplicationException
  {
    List<Integer> ids = markierteIds();
    try
    {
      this.speicher.zuruecksetzen(ids);
      aktualisieren();
      setMeldung(ids.size() + " Kategorie(n) zur\u00fcckgesetzt (erben von oben oder sind offen).");
    }
    catch (Exception e)
    {
      Logger.error("hibiscus.steuer: unable to reset", e);
      throw new ApplicationException("Das Zur\u00fccksetzen konnte nicht gespeichert werden: " + e.getMessage());
    }
  }

  private void postenAnlegen() throws ApplicationException
  {
    String name = this.neuName.getValue() == null ? "" : String.valueOf(this.neuName.getValue()).trim();
    if (name.length() == 0)
      throw new ApplicationException("Bitte erst den Namen des neuen Postens eintragen.");
    String rubrik = this.neuRubrik.getValue() == null ? "" : String.valueOf(this.neuRubrik.getValue()).trim();
    if (rubrik.length() == 0)
      rubrik = "Eigene Rubrik";
    try
    {
      Posten neu = this.speicher.postenNeu(rubrik, name);
      List<Posten> alle = this.speicher.posten();
      this.postenAuswahl.setList(alle);
      for (Posten p : alle)
      {
        if (p.getId() != null && p.getId().equals(neu.getId()))
        {
          this.postenAuswahl.setValue(p);
          break;
        }
      }
      this.neuName.setValue("");
      setMeldung("Posten \"" + neu.getAnzeige() + "\" angelegt und ausgew\u00e4hlt.");
    }
    catch (Exception e)
    {
      Logger.error("hibiscus.steuer: unable to create item", e);
      throw new ApplicationException("Der Posten konnte nicht angelegt werden: " + e.getMessage());
    }
  }

  private void postenVerwalten() throws ApplicationException
  {
    Logger.info("hibiscus.steuer: opening item dialog");
    try
    {
      new PostenDialog(this.speicher).open();
    }
    catch (OperationCanceledException e)
    {
      // Dialog mit Escape geschlossen: die Aenderungen sind trotzdem schon gespeichert
    }
    catch (Throwable e)
    {
      // Auch Fehler wie NoSuchMethodError (Jameica-Version passt nicht) abfangen, damit nie "nichts" geschieht.
      Logger.error("hibiscus.steuer: error in item dialog", e);
      throw new ApplicationException("Die Liste der Posten konnte nicht ge\u00f6ffnet werden (" + e.getClass().getSimpleName() + ": "
          + e.getMessage() + "). Neue Posten legst du mit den Feldern \"Neuer Posten\" und dem Knopf \"Posten anlegen\" an.");
    }
    try
    {
      this.postenAuswahl.setList(this.speicher.posten());
      laden();
    }
    catch (Exception e)
    {
      Logger.error("hibiscus.steuer: unable to reload items", e);
      throw new ApplicationException("Die Posten konnten nicht neu gelesen werden: " + e.getMessage());
    }
  }

  private void setMeldung(String text)
  {
    this.meldung.setValue(text);
    Application.getMessagingFactory().sendMessage(new StatusBarMessage(text, StatusBarMessage.TYPE_SUCCESS));
  }

  private void fehler(String text)
  {
    this.meldung.setValue(text);
    Application.getMessagingFactory().sendMessage(new StatusBarMessage(text, StatusBarMessage.TYPE_ERROR));
  }

  /**
   * Liefert die installierte Version des Plugins als Text.
   * @return die Version oder ein Strich, wenn sie sich nicht ermitteln laesst.
   */
  private String version()
  {
    try
    {
      return String.valueOf(Application.getPluginLoader().getPlugin(SteuerPlugin.class).getManifest().getVersion());
    }
    catch (Throwable t)
    {
      Logger.warn("hibiscus.steuer: version unknown: " + t.getMessage());
      return "-";
    }
  }
}
