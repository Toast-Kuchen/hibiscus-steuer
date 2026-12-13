package hibiscus.steuer.store;

import java.util.List;

import hibiscus.steuer.model.Kat;

/**
 * Liefert die Kategorien. Im Plugin liest {@link HibiscusKategorien} sie aus Hibiscus, im Test kommt eine feste Liste.
 */
public interface KategorieQuelle
{
  /**
   * @return alle Kategorien, wie sie jetzt in Hibiscus stehen.
   * @throws Exception
   */
  public List<Kat> lesen() throws Exception;
}
