package hibiscus.steuer.gui;

import de.willuhn.jameica.gui.AbstractView;
import de.willuhn.jameica.gui.GUI;
import de.willuhn.jameica.gui.util.Container;
import de.willuhn.jameica.gui.util.SimpleContainer;
import de.willuhn.jameica.system.Application;
import de.willuhn.logging.Logger;
import hibiscus.steuer.SteuerPlugin;

/**
 * Die Seite des Steuer-Plugins. Im Stand "Huelle" zeigt sie nur, was kommen soll, und die Version.
 */
public class SteuerView extends AbstractView
{
  /**
   * @see de.willuhn.jameica.gui.AbstractView#bind()
   */
  public void bind() throws Exception
  {
    GUI.getView().setTitle("Steuer");

    Container c = new SimpleContainer(getParent());
    c.addHeadline("Steuer");
    c.addText("Dieses Plugin ist in Vorbereitung und hat noch keine Funktion. Geplant ist eine Jahresansicht: "
        + "Jede Hibiscus-Kategorie wird einmal einem Steuerposten zugeordnet, daraus entstehen Summen je Posten "
        + "als Zeilen zum Eintragen in die Steuersoftware, mit den Einzelbuchungen als Nachweis.", true);
    c.addText("Das Plugin liest nur. Es \u00e4ndert keine Buchungen und ersetzt weder die Steuersoftware noch eine Steuerberatung.", true);
    c.addText("Version: " + version(), true);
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
