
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

### Korak 2: Odpiranje projekta v Android Studiu

1. Odprite **Android Studio**
2. Kliknite **File** → **Open**
3. Poiščite mapo `Pametni-pakentik` in jo izberite
4. Kliknite **OK** in počakajte, da se projekt naloži (prva nalaganja trajajo dlje - do 10 minut)


### Korak 3: Gradnja projekta (Build)

Po naložitvi projekta:

1. Kliknite **Build** → **Make Project** (ali pritisnite **Ctrl+F9**)
2. Počakajte, da se gradnja zaključi
3. V "Build" oknu na dnu ekrana bi morali videti: **"Build completed successfully"**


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
