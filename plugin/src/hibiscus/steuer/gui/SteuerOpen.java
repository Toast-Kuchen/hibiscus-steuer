package hibiscus.steuer.gui;

import de.willuhn.jameica.gui.Action;
import de.willuhn.jameica.gui.GUI;
import de.willuhn.util.ApplicationException;

/**
 * Oeffnet die Steuer-Ansicht (Eintrag im Navigationsbaum).
 */
public class SteuerOpen implements Action
{
  /**
   * @see de.willuhn.jameica.gui.Action#handleAction(java.lang.Object)
   */
  public void handleAction(Object context) throws ApplicationException
  {
    GUI.startView(SteuerView.class.getName(), context);
  }
}
