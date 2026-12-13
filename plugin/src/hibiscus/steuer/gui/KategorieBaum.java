package hibiscus.steuer.gui;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Tree;
import org.eclipse.swt.widgets.TreeColumn;
import org.eclipse.swt.widgets.TreeItem;

import de.willuhn.jameica.gui.parts.TreePart;
import de.willuhn.logging.Logger;
import hibiscus.steuer.model.KategorieKnoten;

/**
 * Der Kategoriebaum mit Haken vor jeder Kategorie. Die Knoten sind einfache Objekte ({@link KategorieKnoten}); der
 * Baum von Jameica holt die Unterkategorien \u00fcber {@link #getChildren(Object)}.
 *
 * Ein Klick auf den Haken meldet sich beim {@link HakenListener}. Nach einer \u00c4nderung kann der Baum mit
 * {@link #aktualisiere(Map)} an Ort und Stelle neue Texte und Haken bekommen, ohne dass er neu aufgebaut wird
 * (Aufklappen, Markierung und Bildlaufposition bleiben).
 */
public class KategorieBaum extends TreePart
{
  /**
   * Wird gerufen, wenn der Benutzer einen Haken setzt oder entfernt.
   */
  public interface HakenListener
  {
    /**
     * @param k der Knoten.
     * @param angehakt true, wenn der Haken jetzt gesetzt ist.
     */
    public void geaendert(KategorieKnoten k, boolean angehakt);
  }

  private final HakenListener hakenListener;
  private Tree swtTree = null;
  private boolean spaltenGesetzt = false;

  /**
   * @param hakenListener bekommt die Klicks auf die Haken.
   */
  public KategorieBaum(HakenListener hakenListener)
  {
    super(new ArrayList<KategorieKnoten>(), null);
    this.hakenListener = hakenListener;
    this.setCheckable(true);
    this.setMulti(true);
    this.addColumn("Kategorie", "name");
    this.addColumn("Art", "art");
    this.addColumn("ESt", "status");
    this.addColumn("Posten", "posten");
  }

  /**
   * @see de.willuhn.jameica.gui.parts.TreePart#getChildren(java.lang.Object)
   */
  @SuppressWarnings("rawtypes")
  protected List getChildren(Object o)
  {
    if (o instanceof KategorieKnoten)
    {
      List<KategorieKnoten> kinder = ((KategorieKnoten) o).getKinder();
      return kinder.isEmpty() ? null : kinder;
    }
    return null;
  }

  /**
   * @see de.willuhn.jameica.gui.parts.TreePart#paint(org.eclipse.swt.widgets.Composite)
   */
  public synchronized void paint(Composite parent) throws RemoteException
  {
    super.paint(parent);
    this.swtTree = finde(parent);
    if (this.swtTree == null)
    {
      Logger.warn("hibiscus.steuer: tree widget not found, checkboxes will not be saved");
      return;
    }
    this.swtTree.addListener(SWT.Selection, new Listener()
    {
      public void handleEvent(Event e)
      {
        if (e.detail != SWT.CHECK || !(e.item instanceof TreeItem))
          return;
        TreeItem item = (TreeItem) e.item;
        Object data = item.getData();
        if (!(data instanceof KategorieKnoten))
          return;
        try
        {
          hakenListener.geaendert((KategorieKnoten) data, item.getChecked());
        }
        catch (Throwable t)
        {
          Logger.error("hibiscus.steuer: error while handling checkbox", t);
        }
      }
    });
  }

  private static Tree finde(Control c)
  {
    if (c instanceof Tree)
      return (Tree) c;
    if (c instanceof Composite)
    {
      for (Control kind : ((Composite) c).getChildren())
      {
        Tree t = finde(kind);
        if (t != null)
          return t;
      }
    }
    return null;
  }

  /**
   * Zeigt die gegebene Liste von Wurzeln an und setzt die Haken (ESt-wirksam) passend zu den Knoten.
   * @param wurzeln die Wurzeln des (gefilterten) Baums.
   * @param angehakt die Knoten, deren Haken gesetzt sein soll (Objekte aus dem Baum).
   */
  public void zeige(List<KategorieKnoten> wurzeln, List<KategorieKnoten> angehakt)
  {
    this.setList(wurzeln);
    if (!angehakt.isEmpty())
      this.setChecked(angehakt.toArray(), true);
    spaltenAnpassen();
  }

  /**
   * Passt die Spaltenbreiten beim ersten Anzeigen an den Inhalt an; sp\u00e4ter bleiben die Breiten, die der Benutzer
   * eingestellt hat.
   */
  private void spaltenAnpassen()
  {
    if (this.spaltenGesetzt || this.swtTree == null || this.swtTree.isDisposed())
      return;
    TreeColumn[] spalten = this.swtTree.getColumns();
    if (spalten.length == 0 || this.swtTree.getItemCount() == 0)
      return;
    for (TreeColumn c : spalten)
      c.pack();
    if (spalten[0].getWidth() < 320)
      spalten[0].setWidth(320);
    this.spaltenGesetzt = true;
  }

  /**
   * Gibt die markierten Kategorien zur\u00fcck (Auswahl mit der Maus, nicht die Haken).
   * @return die markierten Knoten; leer, wenn nichts markiert ist.
   */
  public List<KategorieKnoten> markierte()
  {
    List<KategorieKnoten> liste = new ArrayList<KategorieKnoten>();
    if (this.swtTree == null || this.swtTree.isDisposed())
      return liste;
    for (TreeItem item : this.swtTree.getSelection())
    {
      if (item.getData() instanceof KategorieKnoten)
        liste.add((KategorieKnoten) item.getData());
    }
    return liste;
  }

  /**
   * Aktualisiert Texte, Haken und Daten aller angezeigten Zeilen aus dem vollst\u00e4ndigen, frisch gelesenen Baum.
   * Zeilen, die dort nicht mehr vorkommen, bleiben unver\u00e4ndert.
   * @param neu die Knoten des vollst\u00e4ndigen Baums nach ihrer Kennung.
   */
  public void aktualisiere(Map<Integer, KategorieKnoten> neu)
  {
    if (this.swtTree == null || this.swtTree.isDisposed())
      return;
    this.swtTree.setRedraw(false);
    try
    {
      aktualisiere(this.swtTree.getItems(), neu);
    }
    finally
    {
      this.swtTree.setRedraw(true);
    }
  }

  private void aktualisiere(TreeItem[] items, Map<Integer, KategorieKnoten> neu)
  {
    for (TreeItem item : items)
    {
      Object data = item.getData();
      if (data instanceof KategorieKnoten)
      {
        KategorieKnoten k = neu.get(Integer.valueOf(((KategorieKnoten) data).getId()));
        if (k != null)
        {
          item.setData(k);
          item.setText(0, k.getName());
          item.setText(1, k.getArt());
          item.setText(2, k.getStatus());
          item.setText(3, k.getPosten());
          item.setChecked(k.isEst());
        }
      }
      aktualisiere(item.getItems(), neu);
    }
  }
}
