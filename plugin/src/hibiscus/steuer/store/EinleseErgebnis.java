package hibiscus.steuer.store;

/**
 * Ergebnis des Einlesens der Kategorien aus Hibiscus: wie viele neu sind, ge\u00e4ndert wurden, weggefallen oder
 * wieder da sind.
 */
public class EinleseErgebnis
{
  private int neu;
  private int geaendert;
  private int geloescht;
  private int wiederDa;
  private int unveraendert;

  /**
   * @return Anzahl der neuen Kategorien.
   */
  public int getNeu()
  {
    return this.neu;
  }

  void neuErhoehen()
  {
    this.neu++;
  }

  /**
   * @return Anzahl der Kategorien mit anderem Namen, anderer Oberkategorie oder anderer Art.
   */
  public int getGeaendert()
  {
    return this.geaendert;
  }

  void geaendertErhoehen()
  {
    this.geaendert++;
  }

  /**
   * @return Anzahl der Kategorien, die in Hibiscus nicht mehr vorhanden sind (neu weggefallen).
   */
  public int getGeloescht()
  {
    return this.geloescht;
  }

  void geloeschtErhoehen()
  {
    this.geloescht++;
  }

  /**
   * @return Anzahl der Kategorien, die als gel\u00f6scht markiert waren und wieder in Hibiscus stehen.
   */
  public int getWiederDa()
  {
    return this.wiederDa;
  }

  void wiederDaErhoehen()
  {
    this.wiederDa++;
  }

  /**
   * @return Anzahl der Kategorien ohne \u00c4nderung.
   */
  public int getUnveraendert()
  {
    return this.unveraendert;
  }

  void unveraendertErhoehen()
  {
    this.unveraendert++;
  }

  /**
   * @return eine kurze Meldung f\u00fcr die Statuszeile.
   */
  public String getMeldung()
  {
    StringBuilder sb = new StringBuilder("Kategorien eingelesen: ");
    sb.append(this.neu).append(" neu");
    if (this.geaendert > 0)
      sb.append(", ").append(this.geaendert).append(" ge\u00e4ndert");
    if (this.geloescht > 0)
      sb.append(", ").append(this.geloescht).append(" nicht mehr in Hibiscus");
    if (this.wiederDa > 0)
      sb.append(", ").append(this.wiederDa).append(" wieder da");
    sb.append(", ").append(this.unveraendert).append(" unver\u00e4ndert.");
    return sb.toString();
  }
}
