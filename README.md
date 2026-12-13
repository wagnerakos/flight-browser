# FlightBrowser - Repülőgépjárat-böngésző alkalmazás

## Technikai döntések

 - az egyértelmű kódbázis és a konfiguráció egyszerűsítése érdekében a gettereket/settereket/konstruktorokat explicit kiírom - valós projektben Lombok-ot használnék ezek generálására.
 - a feladat kifejezetten memóriába történő adatbetöltést és onnan való kiszolgálást kér, ezért az adatokat a végleges adatstruktúrára alakítva,
   egy közös DataStore-ban tárolom el, amit a Controller réteg közvetlenül hív (Business rétegnek ilyen formában nincs értelme, csak átjátszóréteg lenne) -
   valós projektben adatbázisból végezném a lekérdezést (esetleges cache megfontolásával), és Business réteg kezelné a lekérdezések és eredmények összeállítását.
 - a feladat nem specifikál az adatok megjelenítéséhez rendezési sorrendet, ezért minden adatnál a betöltési sorrenddel definiálom a determinisztikus sorrendet (pagination-höz szükséges).
