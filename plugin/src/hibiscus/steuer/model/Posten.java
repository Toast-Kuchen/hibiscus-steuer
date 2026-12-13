package hibiscus.steuer.model;

/**
 * Ein Steuerposten: eine Zeile, deren Summe man in der Steuersoftware eintr\u00e4gt, zum Beispiel "Spenden".
 * Die Rubrik ist nur eine \u00dcberschrift zum Gruppieren. Posten und Rubriken kann der Benutzer frei \u00e4ndern;
 * im Programm steht keine Steuerregel.
 */
public class Posten
{
  private String id;
  private String rubrik;
  private String name;

  /**
   * ct. F\u00fcr die Tabelle in der Verwaltung.
   */
  public Posten()
  {
    super();
  }

  /**
   * @param id die Kennung (Text).
   * @param rubrik die \u00dcberschrift, unter der der Posten steht.
   * @param name der Name des Postens.
   */
  public Posten(String id, String rubrik, String name)
  {
    this.id = id;
    this.rubrik = rubrik == null ? "" : rubrik;
    this.name = name == null ? "" : name;
  }

  /**
   * @return die Kennung.
   */
  public String getId()
  {
    return this.id;
  }

  /**
   * @param id die Kennung.
   */
  public void setId(String id)
  {
    this.id = id;
  }

  /**
   * @return die Rubrik.
   */
  public String getRubrik()
  {
    return this.rubrik;
  }

  /**
   * @param rubrik die Rubrik.
   */
  public void setRubrik(String rubrik)
  {
    this.rubrik = rubrik == null ? "" : rubrik;
  }

  /**
   * @return der Name.
   */
  public String getName()
  {
    return this.name;
  }

  /**
   * @param name der Name.
   */
  public void setName(String name)
  {
    this.name = name == null ? "" : name;
  }

  /**
   * @return Rubrik und Name f\u00fcr Auswahllisten.
   */
  public String getAnzeige()
  {
    return this.rubrik.length() == 0 ? this.name : this.rubrik + ": " + this.name;
  }

  /**
   * @see java.lang.Object#toString()
   */
  public String toString()
  {
    return getAnzeige();
  }
}
