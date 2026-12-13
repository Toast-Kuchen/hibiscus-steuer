package hibiscus.steuer.model;

/**
 * Startliste der Posten beim ersten Start. Das ist ein Vorschlag zum Sortieren, keine Steuerberatung und keine Vorgabe:
 * Der Benutzer kann jeden Posten umbenennen, l\u00f6schen oder neu anlegen (Seite "Posten verwalten"). Es stehen nur
 * Bezeichnungen darin, keine Formularzeilen und keine Regeln.
 */
public class PostenStart
{
  /** Die Startposten als Paare Rubrik, Name; die Reihenfolge ist die Anzeigereihenfolge. */
  public final static String[][] LISTE = {
      {"Sonderausgaben", "Spenden und Mitgliedsbeitr\u00e4ge"},
      {"Sonderausgaben", "Kirchensteuer"},
      {"Sonderausgaben", "Versicherungsbeitr\u00e4ge (Vorsorge)"},
      {"Sonderausgaben", "Altersvorsorge (Riester, R\u00fcrup)"},
      {"Sonderausgaben", "Kinderbetreuung und Schulgeld"},
      {"Werbungskosten (Beruf)", "Arbeitsmittel"},
      {"Werbungskosten (Beruf)", "Fortbildung"},
      {"Werbungskosten (Beruf)", "Fahrten zur Arbeit"},
      {"Werbungskosten (Beruf)", "Berufsverb\u00e4nde und Gewerkschaft"},
      {"Werbungskosten (Beruf)", "Telefon und Internet (beruflich)"},
      {"Werbungskosten (Beruf)", "Arbeitszimmer und Homeoffice"},
      {"Au\u00dfergew\u00f6hnliche Belastungen", "Krankheitskosten"},
      {"Au\u00dfergew\u00f6hnliche Belastungen", "Pflegekosten"},
      {"Au\u00dfergew\u00f6hnliche Belastungen", "Unterhalt"},
      {"Steuererm\u00e4\u00dfigung", "Haushaltsnahe Dienstleistungen"},
      {"Steuererm\u00e4\u00dfigung", "Handwerkerleistungen"},
      {"Vermietung (Anlage V)", "Mieteinnahmen"},
      {"Vermietung (Anlage V)", "Nebenkosten und Hausgeld"},
      {"Vermietung (Anlage V)", "Schuldzinsen"},
      {"Vermietung (Anlage V)", "Erhaltungsaufwand und Reparaturen"},
      {"Vermietung (Anlage V)", "Grundsteuer"},
      {"Vermietung (Anlage V)", "Geb\u00e4ude- und Haftpflichtversicherung"},
      {"Vermietung (Anlage V)", "Verwaltung und sonstige Kosten"},
      {"Sonstiges", "Sonstige Einnahmen"},
      {"Sonstiges", "Sonstige Ausgaben"}
  };

  private PostenStart()
  {
    // nur Daten
  }
}
