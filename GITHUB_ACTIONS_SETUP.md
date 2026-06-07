# GitHub Actions Setup Guide

Ovaj dokument objašnjava kako postaviti GitHub Actions za automatsko testiranje i push na DockerHub.

## Korak 1: Postavi GitHub Secrets

1. Idi na GitHub repozitorij: **Settings → Secrets and variables → Actions**
2. Klikni **New repository secret** i dodaj sljedeće:

| Secret Name | Value | Opis |
|---|---|---|
| `DOCKERHUB_USERNAME` | `d1stress` | DockerHub korisničko ime |
| `DOCKERHUB_TOKEN` | `dckr_pat_S2WmRTUVxWUuMyHWk5ZfqeJWbfs` | DockerHub PAT (Personal Access Token) |

**⚠️ Napomena:** Nikada ne commit-uj ove kredencijale direktno u kod! GitHub Secrets čini ih nedostupnima u log-ovima.

## Korak 2: Provjeri workflow datoteku

Workflow je već kreiran u `.github/workflows/ci-cd.yml` i sadrži:

✅ **Test Job** — Pokreće sve testove na svakom PR/push-u  
✅ **Build & Push Job** — Gradi Docker sliku i pushira na DockerHub (samo za `main` i `develop` grane)  
✅ **Lint Job** — Provjerava kod (ako je konfiguriran)  

## Korak 3: Trigger workflow-a

Workflow se automatski pokreće na:
- `git push` na `main` ili `develop` grani
- `git pull request` na `main` ili `develop` grani

## Korak 4: Provjera rezultata

1. Idi na GitHub repozitorij → **Actions** tab
2. Klikni na posljednji workflow run
3. Vidiš status svakog job-a:
   - ✅ **test** — Svi testovi su prošli
   - ✅ **build-and-push** — Slika je pushirana na DockerHub
   - ✅ **lint** — Kod je valjan

## Korak 5: Provjera Docker slike na DockerHub

Nakon uspješnog push-a, nova slika je dostupna na:
```
docker.io/d1stress/programski_jeziki:develop
docker.io/d1stress/programski_jeziki:main
docker.io/d1stress/programski_jeziki:<commit-hash>
```

Pull-aj lokalnu sliku:
```bash
docker pull d1stress/programski_jeziki:develop
```

Pokreni sliku:
```bash
docker run -it d1stress/programski_jeziki:develop /bin/bash
```

## Troubleshooting

### Testovi nisu dostupni (No test reports)
- Provjeri da su testovi kreirani u `composeApp/src/commonTest/kotlin/`
- Provjeri da je `build.gradle.kts` konfiguriran za testove
- Pokreni lokalno: `./gradlew test`

### Push na DockerHub nije uspješan
- Provjeri GitHub Secrets — `DOCKERHUB_USERNAME` i `DOCKERHUB_TOKEN` trebaju biti korektni
- Provjeri DockerHub PAT — token ne smije biti istekao
- Provjeri `docker-compose.yml` — `services.builder` mora biti konfiguriran
- Vidiš log greške u **Actions → workflow run → build-and-push job**

### Gradle wrapper nije izvršiv
- GitHub Actions automatski dodaje `chmod +x ./gradlew`
- Ako greške i dalje postoje, dodaj slijedeće u commit:
  ```bash
  git update-index --chmod=+x gradlew
  git commit -m "Make gradlew executable"
  ```

## Dodatne opcije workflow-a

### Ručno pokreni workflow
1. **Actions** tab → **CI/CD Pipeline** → **Run workflow**
2. Odaberi grani i klikni **Run workflow**

### Disable workflow
1. **Actions** → **Workflows** → **CI/CD Pipeline** → **...** → **Disable workflow**

### View logs
1. **Actions** → Klikni na workflow run
2. Klikni na job (npr. **test**)
3. Provjeri log-ove za greške

---

**Za pitanja ili probleme:**
- Kontaktiraj timlider-a
- Provjeri [GitHub Actions dokumentaciju](https://docs.github.com/en/actions)
- Provjeri [Docker GitHub Actions](https://github.com/docker/build-push-action)
