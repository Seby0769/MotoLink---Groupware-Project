<!-- ====================================================== -->
<!--  MotoLink · Secțiunea vizuală pentru README.md (MOTO-55) -->
<!--  Imaginile se încarcă din docs/assets/                    -->
<!-- ====================================================== -->

## 📱 Design UI/UX

MotoLink este o aplicație mobilă pentru motocicliști: găsești parteneri de drum, descoperi trasee și locuri, iar pe drum ai mereu la îndemână Live Ride și SOS.
Toate ecranele sunt realizate în Figma (390 × 844, dark mode) și construite pe un Design System comun.

> Fișiere Figma: [Micro-interacțiuni, stări de eroare și Profil](https://www.figma.com/design/60g0LKy1rDEX5sJ4Xd4kNV/) · [Onboarding, hartă și locuri](https://www.figma.com/design/tmTVcnY5LzEwDYhu36uslT/Ecrane-colegi-motolink)

---

### 1. Onboarding și ghid de siguranță

<table>
  <tr>
    <td align="center"><img src="/docs/assets/01-onboarding/01-onboarding-bun-venit@2x.png" alt="Ecran de bun venit cu iconiță de scut și trei avantaje: locație în timp real, alertă SOS rapidă și comunitate" width="180"></td>
    <td align="center"><img src="/docs/assets/01-onboarding/02-onboarding-locatie-fundal@2x.png" alt="Ecran care explică de ce aplicația are nevoie de locație în fundal, cu butonul Permite locația" width="180"></td>
    <td align="center"><img src="/docs/assets/01-onboarding/03-onboarding-ghid-sos@2x.png" alt="Exercițiu interactiv SOS: butonul roșu se ține apăsat 3 secunde, fără să trimită o alertă reală" width="180"></td>
    <td align="center"><img src="/docs/assets/01-onboarding/04-onboarding-gata-de-drum@2x.png" alt="Ecran final de onboarding cu bifă verde și lista setărilor activate" width="180"></td>
  </tr>
  <tr>
    <td align="center"><sub>Bun venit</sub></td>
    <td align="center"><sub>Locație în fundal</sub></td>
    <td align="center"><sub>Exercițiu SOS</sub></td>
    <td align="center"><sub>Gata de drum</sub></td>
  </tr>
</table>

Utilizatorul învață din primul minut cum funcționează SOS, printr-un exercițiu care nu trimite nicio alertă.

### 2. Hartă, filtre și locuri

<table>
  <tr>
    <td align="center"><img src="/docs/assets/02-harta/01-harta-filtre-rapide@2x.png" alt="Harta orașului Iași cu puncte de interes, filtre rapide și cardul locului Lacul Ciric" width="180"></td>
    <td align="center"><img src="/docs/assets/02-harta/02-harta-panou-filtre@2x.png" alt="Panou de filtrare a traseelor după tip, dificultate, distanță, starea asfaltului și facilități" width="180"></td>
    <td align="center"><img src="/docs/assets/02-harta/03-harta-rezultate-filtrare@2x.png" alt="Lista traseelor găsite după filtrare, cu distanță, durată și rating" width="180"></td>
  </tr>
  <tr>
    <td align="center"><sub>Hartă cu filtre rapide</sub></td>
    <td align="center"><sub>Panou de filtre</sub></td>
    <td align="center"><sub>Rezultate</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="/docs/assets/02-harta/04-harta-locuri-favorite@2x.png" alt="Lista locurilor favorite cu imagine, distanță și rating" width="180"></td>
    <td align="center"><img src="/docs/assets/02-harta/05-harta-detaliu-rating-facilitati@2x.png" alt="Pagina unui loc cu rating 4,8 și facilitățile pentru motocicliști" width="180"></td>
    <td align="center"><img src="/docs/assets/02-harta/06-harta-detaliu-parcare-recenzii@2x.png" alt="Locurile de parcare moto libere și recenziile altor motocicliști" width="180"></td>
  </tr>
  <tr>
    <td align="center"><sub>Locuri favorite</sub></td>
    <td align="center"><sub>Rating și facilități</sub></td>
    <td align="center"><sub>Parcare și recenzii</sub></td>
  </tr>
</table>

### 3. Live Ride: stări ale semnalului GPS

<table>
  <tr>
    <td align="center"><img src="/docs/assets/03-live-ride-gps/01-gps-semnal-pierdut@2x.png" alt="Harta estompată cu ultima locație cunoscută și Live Ride pus pe pauză după pierderea semnalului GPS" width="180"></td>
    <td align="center"><img src="/docs/assets/03-live-ride-gps/02-gps-reconectare@2x.png" alt="Banner galben și puls animat în jurul poziției, cu progresul găsirii sateliților" width="180"></td>
    <td align="center"><img src="/docs/assets/03-live-ride-gps/03-gps-semnal-restabilit@2x.png" alt="Banner verde de confirmare și statisticile turei: viteză, distanță și timp" width="180"></td>
  </tr>
  <tr>
    <td align="center"><sub>Semnal pierdut</sub></td>
    <td align="center"><sub>Se reconectează</sub></td>
    <td align="center"><sub>Semnal restabilit</sub></td>
  </tr>
</table>

### 4. SOS: confirmarea vizuală a alertei

<table>
  <tr>
    <td align="center"><img src="/docs/assets/04-sos/01-sos-tine-apasat@2x.png" alt="Buton SOS ținut apăsat 3 secunde, cu inel roșu care se umple progresiv" width="160"></td>
    <td align="center"><img src="/docs/assets/04-sos/02-sos-numaratoare@2x.png" alt="Numărătoare inversă de 3 secunde, lista celor anunțați și buton mare Anulează" width="160"></td>
    <td align="center"><img src="/docs/assets/04-sos/03-sos-alerta-trimisa@2x.png" alt="Confirmarea alertei trimise, cu ora, locația și statusul fiecărui destinatar" width="160"></td>
    <td align="center"><img src="/docs/assets/04-sos/04-sos-eroare-trimitere@2x.png" alt="Eroare la trimiterea alertei fără internet, cu reîncercare automată și trimitere prin SMS" width="160"></td>
  </tr>
  <tr>
    <td align="center"><sub>Ține apăsat</sub></td>
    <td align="center"><sub>Numărătoare</sub></td>
    <td align="center"><sub>Alertă trimisă</sub></td>
    <td align="center"><sub>Eroare și reîncercare</sub></td>
  </tr>
</table>

Alerta nu poate fi trimisă din greșeală (apăsare lungă și anulare), iar utilizatorul vede clar cine a primit-o.

### 5. Profil motociclist și garaj

<table>
  <tr>
    <td align="center"><img src="/docs/assets/05-profil/01-profil-motociclist@2x.png" alt="Profilul motociclistului cu statistici, contactul de urgență și motocicleta principală" width="180"></td>
    <td
