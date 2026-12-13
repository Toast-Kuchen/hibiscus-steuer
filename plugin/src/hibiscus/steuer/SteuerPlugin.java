package hibiscus.steuer;

import de.willuhn.jameica.plugin.AbstractPlugin;

/**
 * Basis-Klasse des Plugins "Hibiscus-Steuer".
 * Das Plugin laeuft neben dem unveraenderten Hibiscus. Es liest nur und erzeugt keine Buchungen:
 * Es fasst Umsaetze nach Kategorie zu Jahressummen je Steuerposten zusammen, damit man sie in
 * eine Steuersoftware uebernehmen kann. Es ersetzt weder diese Software noch eine Steuerberatung.
 *
 * Stand "Huelle": Menuepunkt und Platzhalterseite, noch ohne Funktion (siehe docs/KONZEPT.md).
 */
public class SteuerPlugin extends AbstractPlugin
{
  /**
   * ct. Jameica braucht den parameterlosen Konstruktor.
   */
  public SteuerPlugin()
  {
    super();
  }
}
