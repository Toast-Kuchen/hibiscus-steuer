package hibiscus.steuer.gui;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.swt.widgets.Composite;

import de.willuhn.jameica.gui.Action;
import de.willuhn.jameica.gui.dialogs.AbstractDialog;
import de.willuhn.jameica.gui.dialogs.YesNoDialog;
import de.willuhn.jameica.gui.parts.ButtonArea;
import de.willuhn.jameica.gui.parts.TableChangeListener;
import de.willuhn.jameica.gui.parts.TablePart;
import de.willuhn.jameica.gui.util.Container;
import de.willuhn.jameica.gui.util.SimpleContainer;
import de.willuhn.jameica.system.OperationCanceledException;
import de.willuhn.logging.Logger;
import de.willuhn.util.ApplicationException;
import hibiscus.steuer.model.Posten;
import hibiscus.steuer.store.SteuerSpeicher;

/**
 * Dialog zum Verwalten der Posten: umbenennen (in die Zelle klicken), neu anlegen, loeschen.
 * Das ist nur eine Gliederung fuer die Summen; im Programm steht keine Steuerregel.
 */
public class PostenDialog extends AbstractDialog<Object>
{
  private final SteuerSpeicher speicher;
  private TablePart tabelle = null;

  /**
   * @param speicher der Speicher mit den Posten.
   */
  public PostenDialog(SteuerSpeicher speicher)
  {
    super(AbstractDialog.POSITION_CENTER, true);
    this.speicher = speicher;
    this.setTitle("Posten verwalten");
    this.setSize(700, 520);
  }

  /**
   * @see de.willuhn.jameica.gui.dialogs.AbstractDialog#paint(org.eclipse.swt.widgets.Composite)
   */
  protected void paint(Composite parent) throws Exception
  {
    Container c = new SimpleContainer(parent, true);
    c.addText("Posten und Rubriken kannst du frei \u00e4ndern: zum Umbenennen in die Zelle klicken. "
        + "Sie gliedern nur deine Summen und sind keine Steuerregel.", true);

    this.tabelle = new TablePart(new ArrayList<Posten>(this.speicher.posten()), null);
    this.tabelle.setSummary(false);
    this.tabelle.addColumn("Rubrik", "rubrik", null, true);
    this.tabelle.addColumn("Posten", "name", null, true);
    this.tabelle.addChangeListener(new TableChangeListener()
    {
      public void itemChanged(Object object, String attribute, String newValue) throws ApplicationException
      {
        aendern(object, attribute, newValue);
      }
    });
    c.addPart(this.tabelle);

    ButtonArea buttons = new ButtonArea();
    buttons.addButton(new HilfeButton("Neuer Posten",
        "Legt einen neuen Posten an. Rubrik und Name \u00e4nderst du direkt in der Tabelle.", new Action()
    {
      public void handleAction(Object context) throws ApplicationException
      {
        neu();
      }
    }, null, false, "document-new.png"));
    buttons.addButton(new HilfeButton("Markierten Posten l\u00f6schen",
        "L\u00f6scht den markierten Posten. Kategorien mit diesem Posten verlieren ihn, ihr Haken bleibt.", new Action()
    {
      public void handleAction(Object context) throws ApplicationException
      {
        loeschen();
      }
    }, null, false, "user-trash-full.png"));
    buttons.addButton(new HilfeButton("Schlie\u00dfen",
        "Schlie\u00dft die Liste der Posten. \u00c4nderungen sind schon gespeichert.", new Action()
    {
      public void handleAction(Object context) throws ApplicationException
      {
        close();
      }
    }, null, true, "window-close.png"));
    c.addButtonArea(buttons);
  }

  /**
   * @see de.willuhn.jameica.gui.dialogs.AbstractDialog#getData()
   */
  protected Object getData() throws Exception
  {
    return null;
  }

  private void aendern(Object object, String attribute, String newValue) throws ApplicationException
  {
    if (!(object instanceof Posten))
      return;
    Posten p = (Posten) object;
    String rubrik = p.getRubrik();
    String name = p.getName();
    if ("rubrik".equals(attribute))
      rubrik = newValue == null ? "" : newValue.trim();
    else if ("name".equals(attribute))
      name = newValue == null ? "" : newValue.trim();
    if (name.length() == 0)
      throw new ApplicationException("Der Posten braucht einen Namen.");
    try
    {
      this.speicher.postenAendern(p.getId(), rubrik, name);
      p.setRubrik(rubrik);
      p.setName(name);
    }
    catch (Exception e)
    {
      Logger.error("hibiscus.steuer: unable to change item", e);
      throw new ApplicationException("Der Posten konnte nicht gespeichert werden: " + e.getMessage());
    }
  }

  private void neu() throws ApplicationException
  {
    try
    {
      Posten p = this.speicher.postenNeu("Eigene Rubrik", "Neuer Posten");
      this.tabelle.addItem(p);
      this.tabelle.select(p);
    }
    catch (Exception e)
    {
      Logger.error("hibiscus.steuer: unable to create item", e);
      throw new ApplicationException("Der Posten konnte nicht angelegt werden: " + e.getMessage());
    }
  }

  private void loeschen() throws ApplicationException
  {
    Object sel = this.tabelle.getSelection();
    if (!(sel instanceof Posten))
      throw new ApplicationException("Bitte erst einen Posten in der Liste markieren.");
    Posten p = (Posten) sel;
    try
    {
      YesNoDialog d = new YesNoDialog(YesNoDialog.POSITION_CENTER);
      d.setTitle("Posten l\u00f6schen");
      d.setText("Den Posten \"" + p.getAnzeige() + "\" wirklich l\u00f6schen? Kategorien mit diesem Posten haben danach keinen mehr "
          + "(ihr Haken bleibt).");
      Boolean ja = (Boolean) d.open();
      if (ja == null || !ja.booleanValue())
        return;
      this.speicher.postenLoeschen(p.getId());
      this.tabelle.removeItem(p);
    }
    catch (OperationCanceledException e)
    {
      // abgebrochen
    }
    catch (ApplicationException e)
    {
      throw e;
    }
    catch (Exception e)
    {
      Logger.error("hibiscus.steuer: unable to delete item", e);
      throw new ApplicationException("Der Posten konnte nicht gel\u00f6scht werden: " + e.getMessage());
    }
  }

  /**
   * @return die aktuelle Liste der Posten nach den \u00c4nderungen im Dialog.
   * @throws Exception
   */
  public List<Posten> posten() throws Exception
  {
    return this.speicher.posten();
  }
}
