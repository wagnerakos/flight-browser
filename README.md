# FlightBrowser - Repülőgépjárat-böngésző alkalmazás

## Futtatás

### 1. Docker konténerben

A projekt gyökérkönyvtárában:

```bash
# 1. Image építése
docker build -t flight-browser:0.0.1 .

# 2. Konténer indítása
docker run -d --name flight-browser -p 8080:8080 flight-browser:0.0.1
```

### 2. Host gépen (JDK 25 szükséges)

A projekt gyökérkönyvtárában:

**Linux / macOS / Windows PowerShell**

```bash
./mvnw spring-boot:run
```

**Windows cmd**

```
mvnw spring-boot:run
```

### Alkalmazás elérhetősége

<http://localhost:8080>

## Technikai döntések

 - adatforrásnak H2 adatbázist választottam, ami indításkor automatikusan inicializálódik a mellékelt séma- és tesztadat létrehozó szkriptekkel.
 - az egyértelmű kódbázis és a konfiguráció egyszerűsítése érdekében a gettereket/settereket/konstruktorokat explicit kiírom - valós projektben Lombok-ot használnék ezek generálására.
 - a feladat kifejezetten memóriába történő adatbetöltést és onnan való kiszolgálást kér, ezért az adatokat a végleges adatstruktúrára alakítva,
   egy közös DataStore-ban tárolom el, amit a Controller réteg közvetlenül hív (Business rétegnek ilyen formában nincs értelme, csak átjátszóréteg lenne) -
   valós projektben adatbázisból végezném a lekérdezést (esetleges cache megfontolásával), és Business réteg kezelné a lekérdezések és eredmények összeállítását.
 - a feladat nem specifikál az adatok megjelenítéséhez rendezési sorrendet, ezért minden adatnál a betöltési sorrenddel definiálom a determinisztikus sorrendet (pagination-höz szükséges).

## Tesztadatok

 - AI által generált tesztadatok, az alábbi szempontok szerint:
   - Légitársaságok
     - valós légitársaságok
     - 50 db
   - Városok
     - valós városok, megközelítő lakossággal
     - 1000 db
   - Járatok
     - legyenek életszerűek: nagyvárosok között több járat, kisvárosokból csak nagyvárosokba
     - a legalacsonyabb népességű város számítson nagyvárosnak, különben túl kevés járata lenne, ami rontaná a feladat szemléltetését
     - távolság a városok megközelítő valós távolsága alapján, időtartam a távolsággal arányos
     - 50 000 db
