# Vodnik za namestitev - Pametni paketnik

## 🎯 Kaj je Pametni paketnik?

Pametni paketnik je aplikacija, ki omogoča uporabnikom knjižnice (in širše javnosti), da dostopajo do knjig in drugih predmetov tudi izven delovnega časa knjižnice. Sistem avtomatizira izposojo, vrnitev in upravljanje gradiva.

---

## 📋 Predpogoji

Pred začetkom namestitve preverite, da imate na računalniku:

1. **Java Development Kit (JDK)** - verzija 11 ali novejša
   - Preverite verzijo: Odprite ukazni redak in vnesite:
     ```
     java -version
     ```
   - Če dobite napako, morate namestiti JDK z [oracle.com](https://www.oracle.com/java/technologies/downloads/)

2. **Git** - za kloniranje projekta
   - Preverite: `git --version`
   - Če ga nimaš: [git-scm.com](https://git-scm.com/)

3. **Android Studio** (priporočeno)
   - Za razvoj in testiranje: [developer.android.com](https://developer.android.com/studio)

---

## 🚀 Korak za korakom namestitev

### Korak 1: Kloniranje projekta

Odprite ukazni redak in navigirajte do mape, kamor želite shraniti projekt:

```bash
# Navigacija na željeno lokacijo (primer)
cd Dokumenti

# Kloniranje projekta
git clone https://github.com/GhostMan15/Pametni-pakentik.git

# Vstop v mapo projekta
cd Pametni-pakentik
```

**Kaj se je zgodilo?**
- Projekt je sedaj na vašem računalniku
- Imamo vse potrebne datoteke za zagon

---

### Korak 2: Odpiranje projekta v Android Studiu

1. Odprite **Android Studio**
2. Kliknite **File** → **Open**
3. Poiščite mapo `Pametni-pakentik` in jo izberite
4. Kliknite **OK** in počakajte, da se projekt naloži (prva nalaganja trajajo dlje - do 10 minut)

**Kaj se dogaja v ozadju?**
- Android Studio preustvari projekt
- Preuvrsti vse odvisnosti (knjižnice)
- Pripravi okolje za razvoj

---

### Korak 3: Gradnja projekta (Build)

Po naložitvi projekta:

1. Kliknite **Build** → **Make Project** (ali pritisnite **Ctrl+F9**)
2. Počakajte, da se gradnja zaključi
3. V "Build" oknu na dnu ekrana bi morali videti: **"Build completed successfully"**

**Kaj če se pojavi napaka?**
- Preverite, da imate pravilno verzijo JDK
- Poskusite **File** → **Invalidate Caches** → **Invalidate and Restart**

---

### Korak 4: Nastavitev emulatora (za testiranje)

Če želite aplikacijo testirati:

1. Kliknite **Tools** → **Device Manager**
2. Kliknite **Create Device**
3. Izberite tip naprave (npr. Pixel 4) in kliknite **Next**
4. Izberite verzijo Androida (npr. API 34) in kliknite **Next**
5. Potrdite s klikom **Finish**

**Korak 5: Zagon aplikacije**

1. Izberite novo napravo iz menija (zgoraj na vrhu)
2. Kliknite zeleni **Play gumb** (ali **Shift+F10**)
3. Počakajte, da se emulator zažene in aplikacija naloži

---

## 🔍 Preverjanje pravilne namestitve

Če ste videli naslednje, je namestitev uspešna:

✅ Gradnja je uspešna (Build completed successfully)  
✅ Aplikacija se je zagnala v emulatorju  
✅ Vidite prvi zaslon aplikacije  

---

## 🛠️ Poteškoče pri namestitvi

| Težava | Rešitev |
|--------|---------|
| **"Java not found"** | Namestite JDK z [oracle.com](https://www.oracle.com/java/technologies/downloads/) in sledite navodilom |
| **Počasen Build** | To je normalno pri prvem zagonu. Preverite internetno povezavo |
| **Emulator se ne zažene** | Preverite, da je virtualizacija omogočena v BIOS-u |
| **Projekt se ne odpre** | Izbrišite mapo `.gradle` in `.idea` ter poskusite znova |

---

## 📚 Naslednji koraki

Ko je aplikacija nameščena:

1. **Preberite UPORABA.md** - za vodnik po funkcionalnostih
2. **Preglejte primer uporabe #1** - registracija uporabnika
3. **Preglejte primer uporabe #2** - izposoja knjige

---

## 💬 Pomoč in podpora

Če naletite na težave:

1. Preverite [GitHub Issues](https://github.com/GhostMan15/Pametni-pakentik/issues)
2. Preberite dokumentacijo v projektu
3. Vprašajte na forumih Android Studia

---

## 📝 Posebne napomene

- **Prvi build**: Prvih 10 minut je normalno, da gradnja traja dlje
- **Emulator**: Prvi zagon emulatora lahko traja tudi do 5 minut
- **Omrežje**: Preverite internetno povezavo pri preurvstitvi odvisnosti
